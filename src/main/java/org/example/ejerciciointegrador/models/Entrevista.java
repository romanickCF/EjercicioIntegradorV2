package org.example.ejerciciointegrador.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Entidad que representa una entrevista asociada a una oferta.
 * <p>
 * Se corresponde con la tabla {@code entrevista}.
 * </p>
 */
@Data
@Entity
@Table(name = "entrevista")
public class Entrevista {

    /** Formato de fecha y hora usado en la interfaz. */
    public static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Tipos de entrevista que se ofrecen en el formulario. */
    public static final List<String> TIPOS = List.of("Telefónica", "RRHH", "Técnica", "Con el equipo", "Final");

    /** Resultados posibles de una entrevista. */
    public static final List<String> RESULTADOS = List.of("Pendiente", "Superada", "No superada");

    /** Identificador único de la entrevista. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /** Oferta a la que pertenece la entrevista. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_oferta", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Oferta oferta;

    /** Fecha y hora de la entrevista. */
    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    /** Tipo de entrevista (telefónica, técnica, etc.). */
    @Column(name = "tipo", length = 50)
    private String tipo;

    /** Notas libres sobre la entrevista (opcional). */
    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;

    /** Resultado de la entrevista. */
    @Column(name = "resultado", length = 50)
    private String resultado;

    /**
     * Devuelve la fecha y hora con formato dd/MM/yyyy HH:mm.
     *
     * @return la fecha formateada, o cadena vacía si no hay fecha
     */
    public String getFechaTexto() {
        return fecha == null ? "" : fecha.format(FORMATO_FECHA_HORA);
    }
}