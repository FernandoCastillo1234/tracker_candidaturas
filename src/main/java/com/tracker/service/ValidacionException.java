package com.tracker.service;

import java.util.List;

public class ValidacionException extends RuntimeException {

    private final List<String> errores;

    public ValidacionException(List<String> errores) {
        super(String.join("\n", errores));
        this.errores = List.copyOf(errores);
    }

    public ValidacionException(String error) {
        this(List.of(error));
    }

    public List<String> getErrores() {
        return errores;
    }
}
