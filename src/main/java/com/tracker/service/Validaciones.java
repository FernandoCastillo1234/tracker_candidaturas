package com.tracker.service;

/**
 * Comprobaciones de formato compartidas por los servicios.
 */
public final class Validaciones {

    private Validaciones() {
    }

    /**
     * @param texto texto a comprobar
     * @return {@code true} si empieza por http:// o https:// y tiene algo después
     */
    public static boolean esUrl(String texto) {
        if (texto == null) {
            return false;
        }
        String t = texto.trim().toLowerCase();
        return (t.startsWith("http://") && t.length() > 7) || (t.startsWith("https://") && t.length() > 8);
    }

    /**
     * @param texto texto a comprobar
     * @return {@code true} si es nulo o solo contiene espacios
     */
    public static boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
