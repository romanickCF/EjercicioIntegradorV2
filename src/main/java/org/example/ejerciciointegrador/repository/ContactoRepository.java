package org.example.ejerciciointegrador.repository;

import org.example.ejerciciointegrador.models.Contacto;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de {@link Contacto} sobre Hibernate. No gestiona transacciones.
 */
public class ContactoRepository implements Repository<Contacto, Long> {

    private final SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones compartida
     */
    public ContactoRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Contacto> findById(Long id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Contacto.class, id));
    }

    /**
     * {@inheritDoc}
     * <p>Ordenados por empresa y nombre, con la empresa ya cargada.</p>
     */
    @Override
    public List<Contacto> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT c FROM Contacto c JOIN FETCH c.empresa e "
                        + "ORDER BY lower(e.nombre), lower(c.nombre)", Contacto.class)
                .getResultList();
    }

    /**
     * {@inheritDoc}
     * <p>{@code persist} si es nuevo, {@code merge} si ya existe en BD.</p>
     */
    @Override
    public Contacto save(Contacto entity) {
        Session session = sessionFactory.getCurrentSession();
        boolean existe = entity.getId() != null
                && session.find(Contacto.class, entity.getId()) != null;
        if (existe) {
            return session.merge(entity);
        }
        session.persist(entity);
        return entity;
    }

    /** {@inheritDoc} */
    @Override
    public void delete(Contacto entity) {
        sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Recupera los contactos de una empresa, ordenados por nombre.
     *
     * @param idEmpresa identificador de la empresa
     * @return contactos de esa empresa
     */
    public List<Contacto> findByEmpresa(Long idEmpresa) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Contacto c WHERE c.empresa.id = :idEmpresa ORDER BY lower(c.nombre)",
                        Contacto.class)
                .setParameter("idEmpresa", idEmpresa)
                .getResultList();
    }
}