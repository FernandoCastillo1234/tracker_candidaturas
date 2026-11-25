package com.tracker.controller;

import com.tracker.model.EstadoOferta;
import javafx.scene.control.cell.ComboBoxTableCell;

class CeldaEstado<S> extends ComboBoxTableCell<S, EstadoOferta> {

    CeldaEstado() {
        super(EstadoOferta.values());
    }

    @Override
    public void updateItem(EstadoOferta estado, boolean vacia) {
        super.updateItem(estado, vacia);
        for (EstadoOferta e : EstadoOferta.values()) {
            getStyleClass().remove("estado-" + e.getValor());
        }
        if (!vacia && estado != null) {
            getStyleClass().add("estado-" + estado.getValor());
        }
    }
}
