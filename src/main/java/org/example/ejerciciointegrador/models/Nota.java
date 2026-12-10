package org.example.ejerciciointegrador.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entidad que representa una nota del candidato sobre una oferta.
 * <p>
 * Se corresponde con la tabla {@code nota}. Una oferta puede tener varias.
 * </p>
 */
@Data
@Entity
@Table(name = "nota")
public class Nota {

    /** Formato de fecha y hora usado en la interfaz. */
    public static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Identificador único de la nota. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /** Oferta a la que pertenece la nota. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_oferta", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Oferta oferta;

    /** Contenido de la nota. */
    @Column(name = "texto", nullable = false, columnDefinition = "TEXT")
    private String texto;

    /** Fecha y hora en que se creó la nota. */
    @Column(name = "fechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    /**
     * Devuelve la fecha de creación con formato dd/MM/yyyy HH:mm.
     *
     * @return la fecha formateada, o cadena vacía si no hay fecha
     */
    public String getFechaTexto() {
        return fechaCreacion == null ? "" : fechaCreacion.format(FORMATO_FECHA_HORA);
    }
}