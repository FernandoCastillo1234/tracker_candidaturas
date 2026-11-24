package com.tracker.db;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abstracción para obtener conexiones JDBC. Permite sustituir la base de datos
 * real por otra (por ejemplo H2 en memoria) en las pruebas.
 */
@FunctionalInterface
public interface ProveedorConexion {

    /**
     * Abre una nueva conexión. Quien la pide es responsable de cerrarla.
     *
     * @return conexión abierta
     * @throws SQLException si no se puede conectar
     */
    Connection getConexion() throws SQLException;
}
