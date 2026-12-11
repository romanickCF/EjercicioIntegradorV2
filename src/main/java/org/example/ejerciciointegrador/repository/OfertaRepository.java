package org.example.ejerciciointegrador.repository;

import org.example.ejerciciointegrador.models.Oferta;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repositorio de {@link Oferta} sobre Hibernate.
 * <p>
 * Todas las consultas de lista usan {@code JOIN FETCH o.empresa}: HQL ignora el
 * {@code EAGER} de la entidad y, sin el fetch, haría una consulta extra por
 * cada oferta (problema N+1).
 * </p>
 */
public class OfertaRepository implements Repository<Oferta, Long> {

    private final SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones compartida
     */
    public OfertaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Oferta> findById(Long id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Oferta.class, id));
    }

    /**
     * {@inheritDoc}
     * <p>Las más recientes primero.</p>
     */
    @Override
    public List<Oferta> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT o FROM Oferta o JOIN FETCH o.empresa "
                        + "ORDER BY o.fechaPostulacion DESC, o.id DESC", Oferta.class)
                .getResultList();
    }

    /**
     * {@inheritDoc}
     * <p>{@code persist} si es nueva, {@code merge} si ya existe en BD.</p>
     */
    @Override
    public Oferta save(Oferta entity) {
        Session session = sessionFactory.getCurrentSession();
        boolean existe = entity.getId() != null
                && session.find(Oferta.class, entity.getId()) != null;
        if (existe) {
            return session.merge(entity);
        }
        session.persist(entity);
        return entity;
    }

    /**
     * {@inheritDoc}
     * <p>Por los {@code cascade}, borra también sus notas y entrevistas.</p>
     */
    @Override
    public void delete(Oferta entity) {
        sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Busca ofertas combinando los criterios del filtro; los criterios a
     * {@code null} o vacíos se ignoran.
     * <p>
     * El texto se busca en el título y en las notas. Para las notas se usa un
     * {@code EXISTS}, de modo que no se duplican ofertas con varias notas.
     * </p>
     *
     * @param filtro criterios de búsqueda
     * @return ofertas que cumplen todos los criterios, las más recientes primero
     */
    public List<Oferta> buscar(FiltroOferta filtro) {
        StringBuilder hql = new StringBuilder(
                "SELECT o FROM Oferta o JOIN FETCH o.empresa e WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        if (hayTexto(filtro.texto())) {
            hql.append(" AND (lower(o.titulo) LIKE :texto OR EXISTS ("
                    + "SELECT n.id FROM Nota n WHERE n.oferta = o AND lower(n.texto) LIKE :texto))");
            params.put("texto", "%" + filtro.texto().trim().toLowerCase() + "%");
        }
        if (hayTexto(filtro.empresa())) {
            hql.append(" AND lower(e.nombre) LIKE :empresa");
            params.put("empresa", "%" + filtro.empresa().trim().toLowerCase() + "%");
        }
        if (hayTexto(filtro.estado())) {
            hql.append(" AND o.estado = :estado");
            params.put("estado", filtro.estado().trim());
        }
        if (filtro.salarioMin() != null) {
            hql.append(" AND o.salario >= :salarioMin");
            params.put("salarioMin", filtro.salarioMin());
        }
        if (filtro.salarioMax() != null) {
            hql.append(" AND o.salario <= :salarioMax");
            params.put("salarioMax", filtro.salarioMax());
        }
        if (filtro.desde() != null) {
            hql.append(" AND o.fechaPostulacion >= :desde");
            params.put("desde", filtro.desde());
        }
        if (filtro.hasta() != null) {
            hql.append(" AND o.fechaPostulacion <= :hasta");
            params.put("hasta", filtro.hasta());
        }
        hql.append(" ORDER BY o.fechaPostulacion DESC, o.id DESC");

        Query<Oferta> query = sessionFactory.getCurrentSession()
                .createQuery(hql.toString(), Oferta.class);
        params.forEach(query::setParameter);
        return query.getResultList();
    }

    /**
     * Comprueba si ya existe una oferta con la misma empresa, título y fecha.
     * Se usa en la importación del CSV para no duplicar.
     *
     * @param nombreEmpresa nombre de la empresa (sin distinguir mayúsculas)
     * @param titulo        título del puesto (sin distinguir mayúsculas)
     * @param fecha         fecha de postulación
     * @return {@code true} si ya existe
     */
    public boolean existe(String nombreEmpresa, String titulo, LocalDate fecha) {
        Long total = sessionFactory.getCurrentSession()
                .createQuery("SELECT count(o) FROM Oferta o "
                        + "WHERE lower(o.empresa.nombre) = lower(:empresa) "
                        + "AND lower(o.titulo) = lower(:titulo) "
                        + "AND o.fechaPostulacion = :fecha", Long.class)
                .setParameter("empresa", nombreEmpresa.trim())
                .setParameter("titulo", titulo.trim())
                .setParameter("fecha", fecha)
                .getSingleResult();
        return total > 0;
    }

    /**
     * Carga una oferta con su colección de notas ya inicializada.
     *
     * @param id identificador de la oferta
     * @return la oferta con sus notas, o vacío si no existe
     */
    public Optional<Oferta> findByIdConNotas(Long id) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT o FROM Oferta o JOIN FETCH o.empresa "
                        + "LEFT JOIN FETCH o.notas WHERE o.id = :id", Oferta.class)
                .setParameter("id", id)
                .uniqueResultOptional();
    }

    /**
     * Carga una oferta con su colección de entrevistas ya inicializada.
     *
     * @param id identificador de la oferta
     * @return la oferta con sus entrevistas, o vacío si no existe
     */
    public Optional<Oferta> findByIdConEntrevistas(Long id) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT o FROM Oferta o JOIN FETCH o.empresa "
                        + "LEFT JOIN FETCH o.entrevistas WHERE o.id = :id", Oferta.class)
                .setParameter("id", id)
                .uniqueResultOptional();
    }

    private static boolean hayTexto(String s) {
        return s != null && !s.isBlank();
    }
}