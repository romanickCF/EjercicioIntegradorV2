package org.example.ejerciciointegrador.repository;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de acceso a datos (patrón Repository).
 * <p>
 * No conoce Hibernate ni las transacciones: solo define el CRUD. La
 * implementación decide cómo hacerlo y el servicio abre y cierra la transacción.
 * </p>
 *
 * @param <T>  tipo de entidad gestionada
 * @param <ID> tipo del identificador de la entidad
 */
public interface Repository<T, ID> {

    /**
     * Busca una entidad por su identificador.
     *
     * @param id identificador
     * @return {@link Optional} con la entidad si existe, vacío si no
     */
    Optional<T> findById(ID id);

    /**
     * Recupera todas las entidades.
     *
     * @return lista (posiblemente vacía) con todas las entidades
     */
    List<T> findAll();

    /**
     * Guarda una entidad: la crea si es nueva o la actualiza si ya existe.
     *
     * @param entity entidad a guardar
     * @return la entidad guardada (puede ser una instancia distinta)
     */
    T save(T entity);

    /**
     * Elimina una entidad, que debe estar gestionada por la sesión actual.
     *
     * @param entity entidad a eliminar
     */
    void delete(T entity);
}