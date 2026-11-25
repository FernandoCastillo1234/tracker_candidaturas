package com.tracker.service;

import com.tracker.db.DatosException;
import com.tracker.db.ProveedorConexion;

import java.sql.Connection;
import java.sql.SQLException;

public class GestorTransacciones {

    private final ProveedorConexion proveedor;

    public GestorTransacciones(ProveedorConexion proveedor) {
        this.proveedor = proveedor;
    }

    public <T> T consultar(OperacionBD<T> operacion) {
        try (Connection con = proveedor.getConexion()) {
            return operacion.ejecutar(con);
        } catch (SQLException e) {
            throw new DatosException("Error al consultar la base de datos: " + e.getMessage(), e);
        }
    }

    public <T> T enTransaccion(OperacionBD<T> operacion) {
        try (Connection con = proveedor.getConexion()) {
            con.setAutoCommit(false);
            try {
                T resultado = operacion.ejecutar(con);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatosException("Error al guardar en la base de datos: " + e.getMessage(), e);
        }
    }
}
