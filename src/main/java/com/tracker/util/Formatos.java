package com.tracker.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatos de presentación comunes (fechas y salarios) para las pantallas.
 */
public final class Formatos {

    /** Formato de fecha usado en toda la aplicación (igual que en el CSV). */
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Locale ES = Locale.of("es", "ES");

    private Formatos() {
    }

    /**
     * @param fecha fecha a mostrar
     * @return la fecha como dd/MM/yyyy o cadena vacía si es {@code null}
     */
    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : FECHA.format(fecha);
    }

    /**
     * @param salario salario a mostrar
     * @return el salario con separadores y símbolo de euro, o "—" si no se conoce
     */
    public static String salario(Double salario) {
        if (salario == null) {
            return "—";
        }
        NumberFormat formato = NumberFormat.getCurrencyInstance(ES);
        formato.setMaximumFractionDigits(0);
        return formato.format(salario);
    }

    /**
     * @param texto texto a mostrar
     * @return el texto o "—" si está vacío
     */
    public static String texto(String texto) {
        return texto == null || texto.isBlank() ? "—" : texto;
    }

    /**
     * Convierte un importe escrito por el usuario ("24000", "24.000", "24000,50").
     *
     * @param texto texto introducido
     * @return el número o {@code null} si el texto está vacío
     * @throws NumberFormatException si el texto no es un número válido
     */
    public static Double numero(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpio = texto.trim().replace("€", "").replace(" ", "");
        if (limpio.contains(",")) {
            limpio = limpio.replace(".", "").replace(',', '.');
        } else if (limpio.matches("\\d{1,3}(\\.\\d{3})+")) {
            limpio = limpio.replace(".", "");
        }
        return Double.parseDouble(limpio);
    }
}
