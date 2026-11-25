package com.tracker.service;

import java.sql.Connection;
import java.sql.SQLException;

@FunctionalInterface
public interface OperacionBD<T> {

    T ejecutar(Connection con) throws SQLException;
}
