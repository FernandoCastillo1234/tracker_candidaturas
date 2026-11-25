package com.tracker.service;

public final class Validaciones {

    private Validaciones() {
    }

    public static boolean esUrl(String texto) {
        if (texto == null) {
            return false;
        }
        String t = texto.trim().toLowerCase();
        return (t.startsWith("http://") && t.length() > 7) || (t.startsWith("https://") && t.length() > 8);
    }

    public static boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
