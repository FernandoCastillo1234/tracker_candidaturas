package com.tracker.service;

import java.util.List;

/**
 * Resumen de una importación de CSV.
 *
 * @param importadas número de ofertas nuevas guardadas
 * @param duplicadas número de líneas omitidas porque la oferta ya existía
 * @param errores    líneas que no se pudieron importar y su motivo
 */
public record ResultadoImportacion(int importadas, int duplicadas, List<String> errores) {

    public ResultadoImportacion {
        errores = List.copyOf(errores);
    }
}
