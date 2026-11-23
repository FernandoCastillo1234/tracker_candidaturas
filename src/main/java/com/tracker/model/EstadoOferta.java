package com.tracker.model;

/**
 * Estados posibles de una candidatura.
 */
public enum EstadoOferta {
    PENDIENTE("pendiente"),
    ENTREVISTA("entrevista"),
    RECHAZADO("rechazado"),
    ACEPTADO("aceptado");

    private final String valor;

    EstadoOferta(String valor) {
        this.valor = valor;
    }

    /**
     * @return valor tal y como se guarda en la base de datos
     */
    public String getValor() {
        return valor;
    }

    /**
     * Convierte un texto (sin distinguir mayúsculas) en un estado.
     *
     * @param texto valor textual del estado
     * @return el estado correspondiente
     * @throws IllegalArgumentException si el texto no es un estado válido
     */
    public static EstadoOferta desdeTexto(String texto) {
        if (texto != null) {
            for (EstadoOferta estado : values()) {
                if (estado.valor.equalsIgnoreCase(texto.trim())) {
                    return estado;
                }
            }
        }
        throw new IllegalArgumentException("Estado no válido: " + texto);
    }

    @Override
    public String toString() {
        return valor;
    }
}
