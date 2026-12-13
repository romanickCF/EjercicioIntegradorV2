package org.example.ejerciciointegrador.repository;

import org.example.ejerciciointegrador.models.Empresa;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class EmpresaRepository implements Repository<Empresa, Long> {

    private final SessionFactory sessionFactory;

    /**
     * @param sessionFactory fábrica de sesiones compartida
     */
    public EmpresaRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }


    /** {@inheritDoc} */
    @Override
    public Optional<Empresa> findById(Long id) {
        return Optional.ofNullable(sessionFactory.getCurrentSession().find(Empresa.class, id));
    }

    /**
     * {@inheritDoc}
     * <p>Las devuelve ordenadas alfabéticamente por nombre.</p>
     */
    @Override
    public List<Empresa> findAll() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Empresa e ORDER BY lower(e.nombre)", Empresa.class)
                .getResultList();
    }

    /**
     * {@inheritDoc}
     * <p>{@code persist} si es nueva, {@code merge} si ya existe en BD.</p>
     */
    @Override
    public Empresa save(Empresa entity) {
        Session session = sessionFactory.getCurrentSession();
        boolean existe = entity.getId() != null
                && session.find(Empresa.class, entity.getId()) != null;
        if (existe) {
            return session.merge(entity);
        }
        session.persist(entity);
        return entity;
    }

    /**
     * {@inheritDoc}
     * <p>Por los {@code cascade}, borra también sus ofertas (con sus notas y
     * entrevistas) y sus contactos.</p>
     */
    @Override
    public void delete(Empresa entity) {
        sessionFactory.getCurrentSession().remove(entity);
    }

    /**
     * Busca una empresa por nombre sin distinguir mayúsculas de minúsculas.
     *
     * @param nombre nombre a buscar
     * @return la empresa, o vacío si no existe
     */
    public Optional<Empresa> findByNombre(String nombre) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Empresa e WHERE lower(e.nombre) = lower(:nombre)", Empresa.class)
                .setParameter("nombre", nombre.trim())
                .setMaxResults(1)
                .uniqueResultOptional();
    }

    /**
     * Cuenta las ofertas de una empresa.
     *
     * @param idEmpresa identificador de la empresa
     * @return número de ofertas enviadas a esa empresa
     */
    public long contarOfertas(Long idEmpresa) {
        return sessionFactory.getCurrentSession()
                .createQuery("SELECT count(o) FROM Oferta o WHERE o.empresa.id = :idEmpresa", Long.class)
                .setParameter("idEmpresa", idEmpresa)
                .getSingleResult();
    }

}
