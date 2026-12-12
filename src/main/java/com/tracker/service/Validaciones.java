package com.tracker.service;

import java.util.regex.Pattern;

public final class Validaciones {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern TELEFONO = Pattern.compile("^[+0-9 ()-]{6,30}$");

    private Validaciones() {
    }

    public static boolean esUrl(String texto) {
        if (texto == null) {
            return false;
        }
        String t = texto.trim().toLowerCase();
        return (t.startsWith("http://") && t.length() > 7) || (t.startsWith("https://") && t.length() > 8);
    }

    public static boolean esEmail(String texto) {
        return texto != null && EMAIL.matcher(texto.trim()).matches();
    }

    public static boolean esTelefono(String texto) {
        return texto != null && TELEFONO.matcher(texto.trim()).matches();
    }

    public static boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
