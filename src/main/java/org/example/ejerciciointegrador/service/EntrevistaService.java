package org.example.ejerciciointegrador.service;

import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.models.Entrevista;
import org.example.ejerciciointegrador.models.Oferta;
import org.example.ejerciciointegrador.repository.EntrevistaRepository;
import org.example.ejerciciointegrador.repository.OfertaRepository;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Objects;

/**
 * Servicio de negocio de {@link Entrevista}.
 */
@RequiredArgsConstructor
public class EntrevistaService {

    private final SessionFactory sf;
    private final EntrevistaRepository entrevistaRepository;
    private final OfertaRepository ofertaRepository;

    /**
     * Lista las entrevistas de una oferta, por fecha.
     *
     * @param idOferta identificador de la oferta
     * @return entrevistas de esa oferta
     */
    public List<Entrevista> listarPorOferta(Long idOferta) {
        return Transaccion.ejecutar(sf, () -> entrevistaRepository.findByOferta(idOferta));
    }

    /**
     * Crea o actualiza una entrevista. Al crearla se engancha a la oferta que
     * indica {@code entrevista.getOferta()}.
     *
     * @param entrevista datos de la entrevista
     * @return la entrevista guardada
     * @throws IllegalArgumentException si falta la fecha o la oferta, o no existen
     */
    public Entrevista guardar(Entrevista entrevista) {
        if (entrevista == null || entrevista.getFecha() == null) {
            throw new IllegalArgumentException("La fecha de la entrevista es obligatoria.");
        }
        if (entrevista.getOferta() == null || entrevista.getOferta().getId() == null) {
            throw new IllegalArgumentException("La entrevista debe pertenecer a una oferta.");
        }

        return Transaccion.ejecutar(sf, () -> {
            Entrevista destino;
            if (entrevista.getId() == null) {
                Oferta oferta = ofertaRepository.findById(entrevista.getOferta().getId())
                        .orElseThrow(() -> new IllegalArgumentException("La oferta no existe."));
                destino = new Entrevista();
                oferta.addEntrevista(destino);
            } else {
                destino = entrevistaRepository.findById(entrevista.getId())
                        .orElseThrow(() -> new IllegalArgumentException("La entrevista ya no existe."));
            }

            destino.setFecha(entrevista.getFecha());
            destino.setTipo(Validaciones.vacioANull(entrevista.getTipo()));
            destino.setNotas(Validaciones.vacioANull(entrevista.getNotas()));
            destino.setResultado(Validaciones.vacio(entrevista.getResultado())
                    ? "Pendiente" : entrevista.getResultado().trim());
            return entrevistaRepository.save(destino);
        });
    }

    /**
     * Elimina una entrevista: la quita de la lista de su oferta (para mantener
     * sincronizados los dos lados) y la borra.
     *
     * @param id identificador de la entrevista
     * @throws IllegalArgumentException si no existe
     */
    public void eliminar(Long id) {
        Transaccion.ejecutarSinResultado(sf, () -> {
            Entrevista entrevista = entrevistaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("La entrevista no existe."));
            entrevista.getOferta().getEntrevistas()
                    .removeIf(e -> Objects.equals(e.getId(), entrevista.getId()));
            entrevistaRepository.delete(entrevista);
        });
    }
}
