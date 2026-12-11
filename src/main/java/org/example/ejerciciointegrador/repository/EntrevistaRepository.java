package org.example.ejerciciointegrador.repository;

import org.example.ejerciciointegrador.models.Entrevista;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de {@link Entrevista} sobre Hibernate. No gestiona transacciones.
 */
public class EntrevistaRepository implements Repository<Entrevista, Long> {

    private final SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones compartida
     */
    public EntrevistaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Entrevista> findById(Long id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Entrevista.class, id));
    }

    /**
     * {@inheritDoc}
     * <p>Ordenadas por fecha.</p>
     */
    @Override
    public List<Entrevista> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Entrevista e ORDER BY e.fecha", Entrevista.class)
                .getResultList();
    }

    /**
     * {@inheritDoc}
     * <p>{@code persist} si es nueva, {@code merge} si ya existe en BD.</p>
     */
    @Override
    public Entrevista save(Entrevista entity) {
        Session session = sessionFactory.getCurrentSession();
        boolean existe = entity.getId() != null
                && session.find(Entrevista.class, entity.getId()) != null;
        if (existe) {
            return session.merge(entity);
        }
        session.persist(entity);
        return entity;
    }

    /** {@inheritDoc} */
    @Override
    public void delete(Entrevista entity) {
        sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Recupera las entrevistas de una oferta, de la más antigua a la más reciente.
     *
     * @param idOferta identificador de la oferta
     * @return entrevistas de esa oferta
     */
    public List<Entrevista> findByOferta(Long idOferta) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Entrevista e WHERE e.oferta.id = :idOferta ORDER BY e.fecha",
                        Entrevista.class)
                .setParameter("idOferta", idOferta)
                .getResultList();
    }
}