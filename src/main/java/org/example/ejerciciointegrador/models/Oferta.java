package org.example.ejerciciointegrador.models;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad que representa una candidatura (oferta de empleo) del usuario.
 * <p>
 * Se corresponde con la tabla {@code oferta}. Pertenece a una {@link Empresa}
 * y tiene una lista de entrevistas y otra de notas; al borrarla se borran
 * ambas.
 * </p>
 */
@Data
@Entity
@Table(name = "oferta")
public class Oferta {

        /** Formato de fecha usado en el CSV y en la interfaz (dd/MM/yyyy). */
        public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        /** Estados permitidos para una candidatura. */
        public static final List<String> ESTADOS = List.of("pendiente", "entrevista", "rechazado", "aceptado");

        /** Identificador único de la oferta en la base de datos. */
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id", nullable = false)
        private Long id;

        /** Empresa a la que se envía la candidatura. */
        @ManyToOne(fetch = FetchType.EAGER, optional = false)
        @JoinColumn(name = "id_empresa", nullable = false)
        @ToString.Exclude
        @EqualsAndHashCode.Exclude
        private Empresa empresa;

        /** Título del puesto ofertado. */
        @Column(name = "titulo", nullable = false, length = 150)
        private String titulo;

        /** Descripción detallada de la oferta (opcional). */
        @Column(name = "descripcion", columnDefinition = "TEXT")
        private String descripcion;

        /** Estado de la candidatura: pendiente, entrevista, rechazado o aceptado. */
        @Column(name = "estado", nullable = false, length = 20)
        private String estado;

        /** Fecha en la que se envió la candidatura. */
        @Column(name = "fechaPostulacion", nullable = false)
        private LocalDate fechaPostulacion;

        /** Enlace a la oferta original (opcional). */
        @Column(name = "enlace", length = 300)
        private String enlace;

        /** Salario ofrecido (opcional, {@code null} si no se conoce). */
        @Column(name = "salario", precision = 10, scale = 2)
        private BigDecimal salario;

        /** Entrevistas de esta candidatura. */
        @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL)
        @Setter(AccessLevel.NONE)
        @ToString.Exclude
        @EqualsAndHashCode.Exclude
        private List<Entrevista> entrevistas = new ArrayList<>();

        /** Notas del candidato sobre esta candidatura (sustituye al antiguo campo de texto). */
        @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL)
        @Setter(AccessLevel.NONE)
        @ToString.Exclude
        @EqualsAndHashCode.Exclude
        private List<Nota> notas = new ArrayList<>();

        /**
         * Añade una entrevista y mantiene sincronizados los dos lados de la relación.
         *
         * @param entrevista entrevista a añadir
         */
        public void addEntrevista(Entrevista entrevista) {
                entrevista.setOferta(this);
                entrevistas.add(entrevista);
        }

        /**
         * Añade una nota y mantiene sincronizados los dos lados de la relación.
         *
         * @param nota nota a añadir
         */
        public void addNota(Nota nota) {
                nota.setOferta(this);
                notas.add(nota);
        }

        /**
         * Devuelve el nombre de la empresa asociada, para mostrarlo en tablas.
         *
         * @return el nombre de la empresa, o {@code null} si no hay empresa
         */
        public String getEmpresaNombre() {
                return empresa == null ? null : empresa.getNombre();
        }

        /**
         * Comprueba si un texto corresponde a un estado permitido.
         *
         * @param estado texto a comprobar (no distingue mayúsculas de minúsculas)
         * @return {@code true} si es uno de los estados de {@link #ESTADOS}
         */
        public static boolean esEstadoValido(String estado) {
                return estado != null && ESTADOS.contains(estado.trim().toLowerCase());
        }

        /**
         * Construye una oferta a partir de una línea del CSV de candidaturas.
         * <p>
         * Formato esperado:
         * {@code id;titulo;empresa;estado;fechaPostulacion;enlace;notas}.
         * El identificador del CSV se ignora y el salario queda a {@code null}.
         * La empresa devuelta es una instancia provisional que solo tiene el
         * nombre: el servicio de importación debe buscar o crear la empresa real y
         * sustituirla. Si la columna de notas no está vacía, se crea una
         * {@link Nota} con esa fecha de postulación.
         * </p>
         *
         * @param linea línea del CSV (sin la cabecera)
         * @return la oferta construida
         * @throws IllegalArgumentException si faltan columnas, hay campos
         *                                  obligatorios vacíos, el estado no es
         *                                  válido o la fecha no tiene el formato
         *                                  dd/MM/yyyy
         */
        public static Oferta desdeLineaCsv(String linea) {
                String[] c = linea.split(";", -1); // -1 conserva los campos vacíos finales
                if (c.length < 7) {
                        throw new IllegalArgumentException("Se esperaban 7 columnas y hay " + c.length + ": " + linea);
                }

                String titulo = c[1].trim();
                String nombreEmpresa = c[2].trim();
                String estado = c[3].trim().toLowerCase();

                if (titulo.isEmpty() || nombreEmpresa.isEmpty()) {
                        throw new IllegalArgumentException("Título y empresa son obligatorios: " + linea);
                }
                if (!esEstadoValido(estado)) {
                        throw new IllegalArgumentException("Estado no válido '" + c[3] + "' en: " + linea);
                }

                LocalDate fecha;
                try {
                        fecha = LocalDate.parse(c[4].trim(), FORMATO_FECHA);
                } catch (DateTimeParseException e) {
                        throw new IllegalArgumentException("Fecha no válida '" + c[4] + "' (usa dd/MM/yyyy) en: " + linea);
                }

                Empresa empresa = new Empresa();
                empresa.setNombre(nombreEmpresa);

                Oferta oferta = new Oferta();
                oferta.setTitulo(titulo);
                oferta.setEmpresa(empresa);
                oferta.setEstado(estado);
                oferta.setFechaPostulacion(fecha);
                oferta.setEnlace(c[5].trim());

                String textoNota = c[6].trim();
                if (!textoNota.isEmpty()) {
                        Nota nota = new Nota();
                        nota.setTexto(textoNota);
                        nota.setFechaCreacion(fecha.atStartOfDay());
                        oferta.addNota(nota);
                }
                return oferta;
        }

        /**
         * Devuelve la fecha de postulación con formato dd/MM/yyyy.
         *
         * @return la fecha formateada, o cadena vacía si no hay fecha
         */
        public String getFechaTexto() {
                return fechaPostulacion == null ? "" : fechaPostulacion.format(FORMATO_FECHA);
        }

        /**
         * Devuelve el salario como texto para la interfaz.
         *
         * @return el salario con dos decimales y símbolo del euro, o {@code "--"}
         *         si no se conoce
         */
        public String getSalarioTexto() {
                return salario == null ? "--" : String.format("%.2f €", salario);
        }
}