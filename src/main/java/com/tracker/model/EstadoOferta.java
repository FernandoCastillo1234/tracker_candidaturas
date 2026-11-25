package com.tracker.model;

public enum EstadoOferta {
    PENDIENTE("pendiente"),
    ENTREVISTA("entrevista"),
    RECHAZADO("rechazado"),
    ACEPTADO("aceptado");

    private final String valor;

    EstadoOferta(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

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
