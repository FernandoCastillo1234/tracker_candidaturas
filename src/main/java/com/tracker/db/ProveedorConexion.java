package com.tracker.db;

import java.sql.Connection;
import java.sql.SQLException;

@FunctionalInterface
public interface ProveedorConexion {

    Connection getConexion() throws SQLException;
}
