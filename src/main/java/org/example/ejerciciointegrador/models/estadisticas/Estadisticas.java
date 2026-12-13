package org.example.ejerciciointegrador.models.estadisticas;

import java.util.List;

/**
 * Conjunto de estadísticas calculadas en una sola transacción.
 *
 * @param totalOfertas número total de ofertas
 * @param tasaExito    porcentaje de ofertas aceptadas sobre el total (aceptadas / totales)
 * @param porEmpresa   ofertas por empresa, de más a menos
 * @param porEstado    reparto por estado (siempre aparecen los cuatro estados)
 * @param porMes       ofertas por mes de postulación, en orden cronológico
 */
public record Estadisticas(long totalOfertas, double tasaExito,
                           List<OfertasPorEmpresa> porEmpresa,
                           List<ResumenEstado> porEstado,
                           List<OfertasPorMes> porMes) {
}
