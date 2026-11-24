package com.tracker.service;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Operación de acceso a datos que se ejecuta sobre una conexión ya abierta.
 *
 * @param <T> tipo del resultado
 */
@FunctionalInterface
public interface OperacionBD<T> {

    /**
     * @param con conexión abierta (gestionada por {@link GestorTransacciones})
     * @return resultado de la operación
     * @throws SQLException si falla el acceso a datos
     */
    T ejecutar(Connection con) throws SQLException;
}
