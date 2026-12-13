package org.example.ejerciciointegrador.service;

import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.models.Empresa;
import org.example.ejerciciointegrador.repository.EmpresaRepository;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de negocio de {@link Empresa}. Valida, gestiona la transacción y
 * delega el acceso a datos en {@link EmpresaRepository}.
 */
@RequiredArgsConstructor
public class EmpresaService {

    private final SessionFactory sf;
    private final EmpresaRepository empresaRepository;

    /**
     * Lista todas las empresas ordenadas por nombre.
     *
     * @return lista de empresas
     */
    public List<Empresa> listar() {
        return Transaccion.ejecutar(sf, empresaRepository::findAll);
    }

    /**
     * Busca una empresa por su identificador.
     *
     * @param id identificador
     * @return la empresa, o vacío si no existe
     */
    public Optional<Empresa> obtener(Long id) {
        return Transaccion.ejecutar(sf, () -> empresaRepository.findById(id));
    }

    /**
     * Crea o actualiza una empresa.
     * <p>
     * Al editar se copian los campos sobre la entidad cargada de la BD, en
     * lugar de hacer {@code merge} del objeto del formulario, para no tocar sus
     * colecciones de ofertas y contactos.
     * </p>
     *
     * @param empresa datos de la empresa; si su id es {@code null} se crea una nueva
     * @return la empresa guardada
     * @throws IllegalArgumentException si falta el nombre o ya existe otra empresa con ese nombre
     */
    public Empresa guardar(Empresa empresa) {
        if (empresa == null || Validaciones.vacio(empresa.getNombre())) {
            throw new IllegalArgumentException("El nombre de la empresa es obligatorio.");
        }
        final String nombre = empresa.getNombre().trim();

        return Transaccion.ejecutar(sf, () -> {
            Optional<Empresa> mismoNombre = empresaRepository.findByNombre(nombre);
            if (mismoNombre.isPresent() && !mismoNombre.get().getId().equals(empresa.getId())) {
                throw new IllegalArgumentException("Ya existe una empresa llamada " + nombre + ".");
            }

            Empresa destino = (empresa.getId() == null)
                    ? new Empresa()
                    : empresaRepository.findById(empresa.getId())
                    .orElseThrow(() -> new IllegalArgumentException("La empresa ya no existe."));

            destino.setNombre(nombre);
            destino.setSector(Validaciones.vacioANull(empresa.getSector()));
            destino.setWeb(Validaciones.vacioANull(empresa.getWeb()));
            if (empresa.getFechaRegistro() != null) {
                destino.setFechaRegistro(empresa.getFechaRegistro());
            } else if (destino.getFechaRegistro() == null) {
                destino.setFechaRegistro(LocalDate.now());
            }
            return empresaRepository.save(destino);
        });
    }

    /**
     * Devuelve la empresa con ese nombre (sin distinguir mayúsculas) o la crea
     * si no existe. Lo usa el formulario de oferta, donde la empresa se escribe a mano.
     *
     * @param nombre nombre de la empresa
     * @return la empresa existente o la recién creada
     * @throws IllegalArgumentException si el nombre está vacío
     */
    public Empresa buscarOCrear(String nombre) {
        if (Validaciones.vacio(nombre)) {
            throw new IllegalArgumentException("El nombre de la empresa es obligatorio.");
        }
        final String limpio = nombre.trim();
        return Transaccion.ejecutar(sf, () -> empresaRepository.findByNombre(limpio).orElseGet(() -> {
            Empresa nueva = new Empresa();
            nueva.setNombre(limpio);
            nueva.setFechaRegistro(LocalDate.now());
            return empresaRepository.save(nueva);
        }));
    }

    /**
     * Cuenta las ofertas de una empresa (para avisar antes de borrarla).
     *
     * @param id identificador de la empresa
     * @return número de ofertas de esa empresa
     */
    public long contarOfertas(Long id) {
        return Transaccion.ejecutar(sf, () -> empresaRepository.contarOfertas(id));
    }

    /**
     * Elimina una empresa junto con sus ofertas (y sus notas y entrevistas) y sus contactos.
     *
     * @param id identificador de la empresa
     * @throws IllegalArgumentException si la empresa no existe
     */
    public void eliminar(Long id) {
        Transaccion.ejecutarSinResultado(sf, () -> {
            Empresa empresa = empresaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("La empresa no existe."));
            empresaRepository.delete(empresa);
        });
    }
}