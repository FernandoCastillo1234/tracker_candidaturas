package com.tracker.db;

/**
 * Excepción no comprobada que envuelve los errores de acceso a datos para
 * que la capa de interfaz pueda mostrarlos sin depender de JDBC.
 */
public class DatosException extends RuntimeException {

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public DatosException(String mensaje) {
        super(mensaje);
    }
}
