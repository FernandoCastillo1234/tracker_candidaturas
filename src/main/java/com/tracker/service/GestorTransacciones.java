package com.tracker.service;

import com.tracker.db.DatosException;
import com.tracker.db.ProveedorConexion;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abre y cierra las conexiones de los servicios y gestiona las transacciones:
 * si cualquier paso falla se hace {@code rollback} de todos los cambios.
 */
public class GestorTransacciones {

    private final ProveedorConexion proveedor;

    /**
     * @param proveedor origen de las conexiones
     */
    public GestorTransacciones(ProveedorConexion proveedor) {
        this.proveedor = proveedor;
    }

    /**
     * Ejecuta una operación de solo lectura (auto-commit).
     *
     * @param operacion operación a ejecutar
     * @param <T>       tipo del resultado
     * @return resultado de la operación
     * @throws DatosException si falla el acceso a datos
     */
    public <T> T consultar(OperacionBD<T> operacion) {
        try (Connection con = proveedor.getConexion()) {
            return operacion.ejecutar(con);
        } catch (SQLException e) {
            throw new DatosException("Error al consultar la base de datos: " + e.getMessage(), e);
        }
    }

    /**
     * Ejecuta una operación dentro de una transacción. Se confirma solo si
     * todos los pasos terminan bien; en otro caso se deshacen todos.
     *
     * @param operacion operación a ejecutar
     * @param <T>       tipo del resultado
     * @return resultado de la operación
     * @throws DatosException     si falla el acceso a datos
     * @throws RuntimeException   la misma excepción de negocio que lance la operación
     */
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
