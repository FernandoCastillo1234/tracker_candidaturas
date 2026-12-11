package com.tracker.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formatos {

    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Locale ES = Locale.of("es", "ES");

    private Formatos() {
    }

    public static String fechaHora(LocalDateTime fechaHora) {
        return fechaHora == null ? "" : FECHA_HORA.format(fechaHora);
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : FECHA.format(fecha);
    }

    public static String salario(Double salario) {
        if (salario == null) {
            return "—";
        }
        NumberFormat formato = NumberFormat.getCurrencyInstance(ES);
        formato.setMinimumFractionDigits(salario % 1 == 0 ? 0 : 2);
        formato.setMaximumFractionDigits(2);
        return formato.format(salario);
    }

    public static String texto(String texto) {
        return texto == null || texto.isBlank() ? "—" : texto;
    }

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
