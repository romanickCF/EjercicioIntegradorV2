package org.example.ejerciciointegrador.models;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa una empresa a la que se envían candidaturas.
 * <p>
 * Se corresponde con la tabla {@code empresa}. Una empresa tiene varias
 * ofertas y varios contactos; al borrarla se borran también ambos.
 * </p>
 */
@Data
@Entity
@Table(name = "empresa")
public class Empresa {

    /** Formato de fecha usado en la interfaz (dd/MM/yyyy). */
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Identificador único de la empresa en la base de datos. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /** Nombre de la empresa. */
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    /** Sector de actividad (opcional). */
    @Column(name = "sector", length = 100)
    private String sector;

    /** Página web de la empresa (opcional). */
    @Column(name = "web", length = 200)
    private String web;

    /** Fecha en la que se registró la empresa en la aplicación. */
    @Column(name = "fechaRegistro", nullable = false)
    private LocalDate fechaRegistro;

    /** Ofertas enviadas a esta empresa. */
    @OneToMany(mappedBy = "empresa", cascade = CascadeType.ALL, orphanRemoval = true)
    @Setter(AccessLevel.NONE)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Oferta> ofertas = new ArrayList<>();

    /** Personas de contacto en esta empresa. */
    @OneToMany(mappedBy = "empresa", cascade = CascadeType.ALL, orphanRemoval = true)
    @Setter(AccessLevel.NONE)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Contacto> contactos = new ArrayList<>();

    /**
     * Añade una oferta a la empresa y mantiene sincronizados los dos lados de la relación.
     *
     * @param oferta oferta a añadir
     */
    public void addOferta(Oferta oferta) {
        oferta.setEmpresa(this);
        ofertas.add(oferta);
    }

    /**
     * Añade un contacto a la empresa y mantiene sincronizados los dos lados de la relación.
     *
     * @param contacto contacto a añadir
     */
    public void addContacto(Contacto contacto) {
        contacto.setEmpresa(this);
        contactos.add(contacto);
    }

    /**
     * Devuelve la fecha de registro con formato dd/MM/yyyy.
     *
     * @return la fecha formateada, o cadena vacía si no hay fecha
     */
    public String getFechaTexto() {
        return fechaRegistro == null ? "" : fechaRegistro.format(FORMATO_FECHA);
    }

    /**
     * Devuelve el nombre de la empresa, de modo que un {@code ComboBox} la
     * muestre de forma legible.
     *
     * @return el nombre de la empresa
     */
    @Override
    public String toString() {
        return nombre;
    }
}