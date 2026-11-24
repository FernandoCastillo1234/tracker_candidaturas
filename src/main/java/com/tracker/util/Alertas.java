package com.tracker.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

/**
 * Diálogos de aviso reutilizables con el estilo de la aplicación.
 */
public final class Alertas {

    private Alertas() {
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param cabecera resumen del problema
     * @param detalle  explicación para el usuario
     */
    public static void error(String cabecera, String detalle) {
        crear(Alert.AlertType.ERROR, "Error", cabecera, detalle).showAndWait();
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param cabecera resumen
     * @param detalle  explicación
     */
    public static void info(String cabecera, String detalle) {
        crear(Alert.AlertType.INFORMATION, "Información", cabecera, detalle).showAndWait();
    }

    /**
     * Pide confirmación al usuario.
     *
     * @param cabecera pregunta
     * @param detalle  consecuencias de la acción
     * @return {@code true} si el usuario pulsa Aceptar
     */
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
