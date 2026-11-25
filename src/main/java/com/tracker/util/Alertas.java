package com.tracker.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public final class Alertas {

    private Alertas() {
    }

    public static void error(String cabecera, String detalle) {
        crear(Alert.AlertType.ERROR, "Error", cabecera, detalle).showAndWait();
    }

    public static void info(String cabecera, String detalle) {
        crear(Alert.AlertType.INFORMATION, "Información", cabecera, detalle).showAndWait();
    }

    public static boolean confirmar(String cabecera, String detalle) {
        Optional<ButtonType> respuesta =
                crear(Alert.AlertType.CONFIRMATION, "Confirmar", cabecera, detalle).showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private static Alert crear(Alert.AlertType tipo, String titulo, String cabecera, String detalle) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecera);
        alerta.setContentText(detalle);
        alerta.getDialogPane().getStylesheets().add(Navegador.hojaEstilos());
        return alerta;
    }
}
