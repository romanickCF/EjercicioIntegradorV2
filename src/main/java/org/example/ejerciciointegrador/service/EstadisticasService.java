package org.example.ejerciciointegrador.service;

import lombok.RequiredArgsConstructor;
import org.example.ejerciciointegrador.models.Oferta;
import org.example.ejerciciointegrador.models.estadisticas.Estadisticas;
import org.example.ejerciciointegrador.models.estadisticas.OfertasPorEmpresa;
import org.example.ejerciciointegrador.models.estadisticas.OfertasPorMes;
import org.example.ejerciciointegrador.models.estadisticas.ResumenEstado;
import org.example.ejerciciointegrador.repository.EstadisticasRepository;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Map;

/**
 * Servicio que calcula las estadísticas del panel.
 * <p>
 * Ejecuta las tres consultas HQL en una única transacción, de modo que los
 * tres resultados son coherentes entre sí, y calcula en Java los porcentajes.
 * </p>
 */
@RequiredArgsConstructor
public class EstadisticasService {

    private final SessionFactory sf;
    private final EstadisticasRepository estadisticasRepository;

    /**
     * Calcula todas las estadísticas.
     *
     * @return ofertas por empresa, reparto y tasa de éxito por estado, y ofertas por mes
     */
    public Estadisticas calcular() {
        return Transaccion.ejecutar(sf, () -> {
            List<OfertasPorEmpresa> porEmpresa = estadisticasRepository.ofertasPorEmpresa();
            Map<String, Long> porEstado = estadisticasRepository.contarPorEstado();
            List<OfertasPorMes> porMes = estadisticasRepository.ofertasPorMes();

            long total = porEstado.values().stream().mapToLong(Long::longValue).sum();

            // Siempre salen los cuatro estados, aunque alguno tenga 0 ofertas
            List<ResumenEstado> resumen = Oferta.ESTADOS.stream()
                    .map(estado -> {
                        long n = porEstado.getOrDefault(estado, 0L);
                        return new ResumenEstado(estado, n, porcentaje(n, total));
                    })
                    .toList();

            double tasaExito = porcentaje(porEstado.getOrDefault("aceptado", 0L), total);
            return new Estadisticas(total, tasaExito, porEmpresa, resumen, porMes);
        });
    }

    /**
     * Calcula un porcentaje redondeado a un decimal.
     *
     * @param parte parte
     * @param total total (si es 0, el resultado es 0)
     * @return {@code parte / total * 100} con un decimal
     */
    private static double porcentaje(long parte, long total) {
        if (total == 0) {
            return 0.0;
        }
        return Math.round(parte * 1000.0 / total) / 10.0;
    }
}
