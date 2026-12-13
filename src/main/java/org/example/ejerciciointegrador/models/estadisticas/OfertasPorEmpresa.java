package org.example.ejerciciointegrador.models.estadisticas;

/**
 * Número de ofertas enviadas a una empresa.
 *
 * @param empresa nombre de la empresa
 * @param total   ofertas enviadas (0 si todavía no tiene ninguna)
 */
public record OfertasPorEmpresa(String empresa, long total) {
}
