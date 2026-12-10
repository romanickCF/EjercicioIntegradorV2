package org.example.ejerciciointegrador;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Proveedor del {@link SessionFactory} de Hibernate para toda la aplicación.
 *
 * <p>El {@code SessionFactory} es costoso de crear y está pensado para vivir
 * durante toda la app, por eso se construye una única vez (patrón Singleton)
 * a partir de {@code hibernate.cfg.xml} con {@link Configuration#configure()}.</p>
 *
 * <p>Es seguro compartirlo entre hilos: internamente crea las
 * {@link org.hibernate.Session}, que sí son de un solo hilo/uso. No debe
 * cerrarse tras cada operación.</p>
 *
 * <p>El constructor es privado para impedir instancias y forzar el uso de
 * {@link #getSessionFactory()}.</p>
 */
public class SessionFactoryProvider {

    /** Instancia única, creada al cargar la clase. */
    private static final SessionFactory sessionFactory =
            new Configuration().configure().buildSessionFactory();

    private SessionFactoryProvider() {}

    /**
     * Devuelve la instancia compartida del {@code SessionFactory}.
     *
     * @return el {@link SessionFactory} configurado con {@code hibernate.cfg.xml}
     */
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}