package com.tracker.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class EstadoOfertaConverter implements AttributeConverter<EstadoOferta, String> {

    @Override
    public String convertToDatabaseColumn(EstadoOferta estado) {
        return estado == null ? null : estado.getValor();
    }

    @Override
    public EstadoOferta convertToEntityAttribute(String valor) {
        return valor == null ? null : EstadoOferta.desdeTexto(valor);
    }
}
