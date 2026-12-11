package org.example.ejerciciointegrador.repository;

import org.example.ejerciciointegrador.models.Nota;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de {@link Nota} sobre Hibernate. No gestiona transacciones.
 */
public class NotaRepository implements Repository<Nota, Long> {

    private final SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones compartida
     */
    public NotaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Nota> findById(Long id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Nota.class, id));
    }

    /**
     * {@inheritDoc}
     * <p>Las más recientes primero.</p>
     */
    @Override
    public List<Nota> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Nota n ORDER BY n.fechaCreacion DESC", Nota.class)
                .getResultList();
    }

    /**
     * {@inheritDoc}
     * <p>{@code persist} si es nueva, {@code merge} si ya existe en BD.</p>
     */
    @Override
    public Nota save(Nota entity) {
        Session session = sessionFactory.getCurrentSession();
        boolean existe = entity.getId() != null
                && session.find(Nota.class, entity.getId()) != null;
        if (existe) {
            return session.merge(entity);
        }
        session.persist(entity);
        return entity;
    }

    /** {@inheritDoc} */
    @Override
    public void delete(Nota entity) {
        sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Recupera las notas de una oferta, la más reciente primero.
     *
     * @param idOferta identificador de la oferta
     * @return notas de esa oferta
     */
    public List<Nota> findByOferta(Long idOferta) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Nota n WHERE n.oferta.id = :idOferta ORDER BY n.fechaCreacion DESC",
                        Nota.class)
                .setParameter("idOferta", idOferta)
                .getResultList();
    }
}