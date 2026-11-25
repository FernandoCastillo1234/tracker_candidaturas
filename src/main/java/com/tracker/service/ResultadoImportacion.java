package com.tracker.service;

import java.util.List;

public record ResultadoImportacion(int importadas, int duplicadas, List<String> errores) {

    public ResultadoImportacion {
        errores = List.copyOf(errores);
    }
}
