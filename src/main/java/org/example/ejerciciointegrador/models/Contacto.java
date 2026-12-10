package org.example.ejerciciointegrador.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Entidad que representa una persona de contacto en una empresa.
 * <p>
 * Se corresponde con la tabla {@code contacto}. Una empresa puede tener varios.
 * </p>
 */
@Data
@Entity
@Table(name = "contacto")
public class Contacto {

    /** Identificador único del contacto. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /** Empresa en la que trabaja el contacto. */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_empresa", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Empresa empresa;

    /** Nombre de la persona. */
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    /** Cargo o puesto (opcional). */
    @Column(name = "cargo", length = 100)
    private String cargo;

    /** Correo electrónico (opcional). */
    @Column(name = "email", length = 150)
    private String email;

    /** Teléfono (opcional). */
    @Column(name = "telefono", length = 30)
    private String telefono;
}