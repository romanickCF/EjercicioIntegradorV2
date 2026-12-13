package org.example.ejerciciointegrador.service;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.function.Supplier;

/**
 * Utilidad que ejecuta un bloque de código dentro de una transacción de Hibernate.
 * <p>
 * Hace lo mismo que cada método de {@code EquipoService} en clase: abre la
 * transacción con {@code getCurrentSession()}, ejecuta el trabajo y hace
 * {@code commit}, o {@code rollback} si hay cualquier {@link RuntimeException}.
 * Está escrito una sola vez para no repetir el {@code try/catch} en cada método.
 * </p>
 * <p>
 * Regla: un método de servicio es una única transacción. No se debe llamar a
 * otro método transaccional desde dentro de un bloque.
 * </p>
 */
public final class Transaccion {

    private Transaccion() {
    }

    /**
     * Ejecuta un trabajo que devuelve un resultado (consultas y altas).
     *
     * @param sf      fábrica de sesiones compartida
     * @param trabajo código a ejecutar con la transacción activa
     * @param <T>     tipo del resultado
     * @return lo que devuelva el trabajo
     * @throws RuntimeException la que lance el trabajo, tras hacer rollback
     */
    public static <T> T ejecutar(SessionFactory sf, Supplier<T> trabajo) {
        Session session = sf.getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            T resultado = trabajo.get();
            tx.commit();
            return resultado;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Ejecuta un trabajo que no devuelve nada (borrados y cambios).
     *
     * @param sf      fábrica de sesiones compartida
     * @param trabajo código a ejecutar con la transacción activa
     * @throws RuntimeException la que lance el trabajo, tras hacer rollback
     */
    public static void ejecutarSinResultado(SessionFactory sf, Runnable trabajo) {
        ejecutar(sf, () -> {
            trabajo.run();
            return null;
        });
    }
}