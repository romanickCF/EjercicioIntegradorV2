package org.example.ejerciciointegrador.service;

import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.models.Empresa;
import org.example.ejerciciointegrador.models.Oferta;
import org.example.ejerciciointegrador.repository.EmpresaRepository;
import org.example.ejerciciointegrador.repository.FiltroOferta;
import org.example.ejerciciointegrador.repository.OfertaRepository;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio de negocio de {@link Oferta}. Valida, gestiona la transacción y
 * delega el acceso a datos en los repositorios.
 */
@RequiredArgsConstructor
public class OfertaService {

    private final SessionFactory sf;
    private final OfertaRepository ofertaRepository;
    private final EmpresaRepository empresaRepository;

    /**
     * Lista todas las ofertas, las más recientes primero.
     *
     * @return lista de ofertas con su empresa cargada
     */
    public List<Oferta> listar() {
        return Transaccion.ejecutar(sf, ofertaRepository::findAll);
    }

    /**
     * Busca ofertas combinando los criterios del filtro.
     *
     * @param filtro criterios; si es {@code null} se devuelven todas
     * @return ofertas que cumplen el filtro
     */
    public List<Oferta> buscar(FiltroOferta filtro) {
        FiltroOferta f = (filtro == null) ? FiltroOferta.vacio() : filtro;
        return Transaccion.ejecutar(sf, () -> ofertaRepository.buscar(f));
    }

    /**
     * Carga una oferta con sus notas y entrevistas ya inicializadas, para poder
     * mostrarlas fuera de la transacción sin {@code LazyInitializationException}.
     *
     * @param id identificador de la oferta
     * @return la oferta con su detalle, o vacío si no existe
     */
    public Optional<Oferta> obtenerConDetalle(Long id) {
        return Transaccion.ejecutar(sf, () -> {
            Optional<Oferta> oferta = ofertaRepository.findByIdConNotas(id);
            // Misma instancia gestionada: esta segunda consulta rellena también 'entrevistas'
            oferta.ifPresent(o -> ofertaRepository.findByIdConEntrevistas(id));
            return oferta;
        });
    }

    /**
     * Crea o actualiza una oferta.
     * <p>
     * Al editar se copian los campos sobre la entidad cargada de la BD, en lugar
     * de hacer {@code merge} del objeto del formulario, que trae vacías las
     * listas de notas y entrevistas. Si cambia la empresa, la oferta se mueve de
     * la lista de la antigua a la de la nueva (por eso esas listas no usan
     * {@code orphanRemoval}, que la borraría en vez de moverla).
     * </p>
     *
     * @param oferta datos de la oferta; su empresa debe existir ya en la BD
     * @return la oferta guardada
     * @throws IllegalArgumentException si algún dato no es válido o la empresa no existe
     */
    public Oferta guardar(Oferta oferta) {
        validar(oferta);

        return Transaccion.ejecutar(sf, () -> {
            Empresa empresa = empresaRepository.findById(oferta.getEmpresa().getId())
                    .orElseThrow(() -> new IllegalArgumentException("La empresa seleccionada no existe."));

            Oferta destino = (oferta.getId() == null)
                    ? new Oferta()
                    : ofertaRepository.findById(oferta.getId())
                            .orElseThrow(() -> new IllegalArgumentException("La oferta ya no existe."));

            Empresa anterior = destino.getEmpresa();
            if (anterior == null || !anterior.getId().equals(empresa.getId())) {
                if (anterior != null) {
                    anterior.getOfertas().removeIf(o -> Objects.equals(o.getId(), destino.getId()));
                }
                empresa.addOferta(destino);
            }
            destino.setTitulo(oferta.getTitulo().trim());
            destino.setDescripcion(Validaciones.vacioANull(oferta.getDescripcion()));
            destino.setEstado(oferta.getEstado().trim().toLowerCase());
            destino.setFechaPostulacion(oferta.getFechaPostulacion());
            destino.setEnlace(Validaciones.vacioANull(oferta.getEnlace()));
            destino.setSalario(oferta.getSalario());
            return ofertaRepository.save(destino);
        });
    }

    /**
     * Cambia el estado de una oferta. No hay {@code UPDATE} explícito: Hibernate
     * detecta el cambio en la entidad gestionada y lo guarda al hacer commit.
     *
     * @param id     identificador de la oferta
     * @param estado nuevo estado (pendiente, entrevista, rechazado o aceptado)
     * @return la oferta actualizada
     * @throws IllegalArgumentException si el estado no es válido o la oferta no existe
     */
    public Oferta cambiarEstado(Long id, String estado) {
        if (!Oferta.esEstadoValido(estado)) {
            throw new IllegalArgumentException("Estado no válido: " + estado);
        }
        return Transaccion.ejecutar(sf, () -> {
            Oferta oferta = ofertaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("La oferta no existe."));
            oferta.setEstado(estado.trim().toLowerCase());
            return oferta;
        });
    }

    /**
     * Elimina una oferta junto con sus notas y entrevistas.
     *
     * @param id identificador de la oferta
     * @throws IllegalArgumentException si la oferta no existe
     */
    public void eliminar(Long id) {
        Transaccion.ejecutarSinResultado(sf, () -> {
            Oferta oferta = ofertaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("La oferta no existe."));
            ofertaRepository.delete(oferta);
        });
    }

    private static void validar(Oferta oferta) {
        if (oferta == null) {
            throw new IllegalArgumentException("La oferta es obligatoria.");
        }
        if (Validaciones.vacio(oferta.getTitulo())) {
            throw new IllegalArgumentException("El título es obligatorio.");
        }
        if (oferta.getEmpresa() == null || oferta.getEmpresa().getId() == null) {
            throw new IllegalArgumentException("Debes seleccionar una empresa.");
        }
        if (!Oferta.esEstadoValido(oferta.getEstado())) {
            throw new IllegalArgumentException("El estado no es válido.");
        }
        if (oferta.getFechaPostulacion() == null) {
            throw new IllegalArgumentException("La fecha de postulación es obligatoria.");
        }
        if (oferta.getSalario() != null && oferta.getSalario().signum() < 0) {
            throw new IllegalArgumentException("El salario no puede ser negativo.");
        }
    }
}
