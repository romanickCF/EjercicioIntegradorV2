package org.example.ejerciciointegrador.models.estadisticas;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * Número de ofertas enviadas en un mes concreto.
 *
 * @param mes   año y mes de la fecha de postulación
 * @param total ofertas enviadas ese mes
 */
public record OfertasPorMes(YearMonth mes, long total) {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("MM/yyyy");

    /**
     * Devuelve el mes como texto para ejes y tablas.
     *
     * @return el mes con formato MM/yyyy
     */
    public String etiqueta() {
        return mes.format(FORMATO);
    }
}
