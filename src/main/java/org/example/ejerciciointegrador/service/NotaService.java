package org.example.ejerciciointegrador.service;

import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.models.Nota;
import org.example.ejerciciointegrador.models.Oferta;
import org.example.ejerciciointegrador.repository.NotaRepository;
import org.example.ejerciciointegrador.repository.OfertaRepository;
import org.hibernate.SessionFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Servicio de negocio de {@link Nota}: CRUD completo de las notas de una oferta.
 */
@RequiredArgsConstructor
public class NotaService {

    private final SessionFactory sf;
    private final NotaRepository notaRepository;
    private final OfertaRepository ofertaRepository;

    /**
     * Lista las notas de una oferta, la más reciente primero.
     *
     * @param idOferta identificador de la oferta
     * @return notas de esa oferta
     */
    public List<Nota> listarPorOferta(Long idOferta) {
        return Transaccion.ejecutar(sf, () -> notaRepository.findByOferta(idOferta));
    }

    /**
     * Crea una nota para una oferta con la fecha y hora actuales.
     *
     * @param idOferta identificador de la oferta
     * @param texto    contenido de la nota
     * @return la nota creada
     * @throws IllegalArgumentException si el texto está vacío o la oferta no existe
     */
    public Nota crear(Long idOferta, String texto) {
        if (Validaciones.vacio(texto)) {
            throw new IllegalArgumentException("El texto de la nota no puede estar vacío.");
        }
        return Transaccion.ejecutar(sf, () -> {
            Oferta oferta = ofertaRepository.findById(idOferta)
                    .orElseThrow(() -> new IllegalArgumentException("La oferta no existe."));
            Nota nota = new Nota();
            nota.setTexto(texto.trim());
            nota.setFechaCreacion(LocalDateTime.now());
            oferta.addNota(nota);
            return notaRepository.save(nota);
        });
    }

    /**
     * Cambia el texto de una nota existente.
     *
     * @param id    identificador de la nota
     * @param texto nuevo contenido
     * @return la nota actualizada
     * @throws IllegalArgumentException si el texto está vacío o la nota no existe
     */
    public Nota editar(Long id, String texto) {
        if (Validaciones.vacio(texto)) {
            throw new IllegalArgumentException("El texto de la nota no puede estar vacío.");
        }
        return Transaccion.ejecutar(sf, () -> {
            Nota nota = notaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("La nota no existe."));
            nota.setTexto(texto.trim());
            return nota;
        });
    }

    /**
     * Elimina una nota: la quita de la lista de su oferta y la borra.
     *
     * @param id identificador de la nota
     * @throws IllegalArgumentException si no existe
     */
    public void eliminar(Long id) {
        Transaccion.ejecutarSinResultado(sf, () -> {
            Nota nota = notaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("La nota no existe."));
            nota.getOferta().getNotas().removeIf(n -> Objects.equals(n.getId(), nota.getId()));
            notaRepository.delete(nota);
        });
    }
}
