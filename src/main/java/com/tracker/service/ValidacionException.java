package com.tracker.service;

import java.util.List;

/**
 * Error de reglas de negocio o de validación de datos. Contiene la lista de
 * problemas encontrados para mostrarlos juntos en el formulario.
 */
public class ValidacionException extends RuntimeException {

    private final List<String> errores;

    /**
     * @param errores mensajes de error (al menos uno)
     */
    public ValidacionException(List<String> errores) {
        super(String.join("\n", errores));
        this.errores = List.copyOf(errores);
    }

    /**
     * @param error mensaje de error
     */
    public ValidacionException(String error) {
        this(List.of(error));
    }

    /**
     * @return mensajes de error
     */
    public List<String> getErrores() {
        return errores;
    }
}
