package org.example.ejerciciointegrador.repository;

import org.example.ejerciciointegrador.models.estadisticas.OfertasPorEmpresa;
import org.example.ejerciciointegrador.models.estadisticas.OfertasPorMes;
import org.hibernate.SessionFactory;

import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Consultas HQL de agregación para el panel de estadísticas.
 * <p>
 * No implementa {@link Repository} porque no gestiona una entidad: devuelve
 * filas agregadas ({@code GROUP BY}). Igual que el resto de repositorios, usa
 * {@code getCurrentSession()} y no gestiona transacciones.
 * </p>
 */
public class EstadisticasRepository {

    private final SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones compartida
     */
    public EstadisticasRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Cuenta las ofertas de cada empresa, incluidas las que no tienen ninguna
     * (por eso es un {@code LEFT JOIN}).
     *
     * @return una fila por empresa, de más a menos ofertas
     */
    public List<OfertasPorEmpresa> ofertasPorEmpresa() {
        List<Object[]> filas = sessionFactory.getCurrentSession()
                .createQuery("SELECT e.nombre, count(o) FROM Empresa e LEFT JOIN e.ofertas o "
                        + "GROUP BY e.id, e.nombre ORDER BY count(o) DESC, e.nombre", Object[].class)
                .getResultList();
        return filas.stream()
                .map(f -> new OfertasPorEmpresa((String) f[0], ((Number) f[1]).longValue()))
                .toList();
    }

    /**
     * Cuenta las ofertas de cada estado. Solo aparecen los estados que tienen
     * al menos una oferta.
     *
     * @return mapa estado → número de ofertas
     */
    public Map<String, Long> contarPorEstado() {
        List<Object[]> filas = sessionFactory.getCurrentSession()
                .createQuery("SELECT o.estado, count(o) FROM Oferta o GROUP BY o.estado", Object[].class)
                .getResultList();
        Map<String, Long> resultado = new LinkedHashMap<>();
        for (Object[] f : filas) {
            resultado.put((String) f[0], ((Number) f[1]).longValue());
        }
        return resultado;
    }

    /**
     * Cuenta las ofertas por mes de postulación, agrupando por año y mes.
     *
     * @return una fila por mes con ofertas, en orden cronológico
     */
    public List<OfertasPorMes> ofertasPorMes() {
        List<Object[]> filas = sessionFactory.getCurrentSession()
                .createQuery("SELECT year(o.fechaPostulacion), month(o.fechaPostulacion), count(o) "
                        + "FROM Oferta o "
                        + "GROUP BY year(o.fechaPostulacion), month(o.fechaPostulacion) "
                        + "ORDER BY year(o.fechaPostulacion), month(o.fechaPostulacion)", Object[].class)
                .getResultList();
        return filas.stream()
                .map(f -> new OfertasPorMes(
                        YearMonth.of(((Number) f[0]).intValue(), ((Number) f[1]).intValue()),
                        ((Number) f[2]).longValue()))
                .toList();
    }
}
