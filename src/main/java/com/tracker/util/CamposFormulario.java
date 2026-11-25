package com.tracker.util;

import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Control;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

import java.util.regex.Pattern;

public final class CamposFormulario {

    private static final String CLASE_ERROR = "campo-error";
    private static final Pattern IMPORTE = Pattern.compile("[0-9.,]*");

    private CamposFormulario() {
    }

    public static void marcarError(Control campo, boolean error) {
        campo.getStyleClass().remove(CLASE_ERROR);
        if (error) {
            campo.getStyleClass().add(CLASE_ERROR);
        }
    }

    public static boolean obligatorio(TextInputControl campo) {
        boolean vacio = campo.getText() == null || campo.getText().isBlank();
        marcarError(campo, vacio);
        return !vacio;
    }

    public static boolean obligatorio(ComboBoxBase<?> campo) {
        boolean vacio = campo.getValue() == null;
        marcarError(campo, vacio);
        return !vacio;
    }

    public static void limpiarAlEditar(Control... campos) {
        for (Control campo : campos) {
            if (campo instanceof TextInputControl texto) {
                texto.textProperty().addListener((obs, antes, ahora) -> marcarError(campo, false));
            } else if (campo instanceof ComboBoxBase<?> selector) {
                selector.valueProperty().addListener((obs, antes, ahora) -> marcarError(campo, false));
            }
        }
    }

    public static void limitarLongitud(TextInputControl campo, int maximo) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().length() <= maximo ? cambio : null));
    }

    public static void soloImporte(TextInputControl campo) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                IMPORTE.matcher(cambio.getControlNewText()).matches() ? cambio : null));
    }
}
