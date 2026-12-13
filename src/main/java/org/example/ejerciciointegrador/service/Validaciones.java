package org.example.ejerciciointegrador.service;

/**
 * Utilidades de texto compartidas por los servicios.
 */
final class Validaciones {

    private Validaciones() {
    }

    /**
     * Indica si un texto es nulo o está en blanco.
     *
     * @param texto texto a comprobar
     * @return {@code true} si es {@code null} o solo tiene espacios
     */
    static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

    /**
     * Normaliza un campo opcional: recorta espacios y convierte el vacío en {@code null}.
     *
     * @param texto texto a normalizar
     * @return el texto recortado, o {@code null} si estaba vacío
     */
    static String vacioANull(String texto) {
        return vacio(texto) ? null : texto.trim();
    }
}