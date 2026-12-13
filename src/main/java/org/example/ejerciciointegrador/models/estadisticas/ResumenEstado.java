package org.example.ejerciciointegrador.models.estadisticas;

/**
 * Cuántas ofertas hay en un estado y qué porcentaje del total suponen.
 *
 * @param estado     estado de la candidatura (pendiente, entrevista, rechazado o aceptado)
 * @param total      número de ofertas en ese estado
 * @param porcentaje porcentaje sobre el total de ofertas, con un decimal
 */
public record ResumenEstado(String estado, long total, double porcentaje) {
}
