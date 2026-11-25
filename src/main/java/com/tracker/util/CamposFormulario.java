package com.tracker.util;

import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Control;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

import java.util.regex.Pattern;

/**
 * Utilidades de validación visual de formularios: marcan en rojo los campos
 * incorrectos y limitan lo que se puede escribir en cada campo.
 */
public final class CamposFormulario {

    private static final String CLASE_ERROR = "campo-error";
    private static final Pattern IMPORTE = Pattern.compile("[0-9.,]*");

    private CamposFormulario() {
    }

    /**
     * @param campo campo a marcar o desmarcar
     * @param error {@code true} para resaltarlo como incorrecto
     */
    public static void marcarError(Control campo, boolean error) {
        campo.getStyleClass().remove(CLASE_ERROR);
        if (error) {
            campo.getStyleClass().add(CLASE_ERROR);
        }
    }

    /**
     * @param campo campo de texto obligatorio
     * @return {@code true} si tiene contenido; si no, lo marca en rojo
     */
    public static boolean obligatorio(TextInputControl campo) {
        boolean vacio = campo.getText() == null || campo.getText().isBlank();
        marcarError(campo, vacio);
        return !vacio;
    }

    /**
     * @param campo selector obligatorio (ComboBox o DatePicker)
     * @return {@code true} si tiene un valor; si no, lo marca en rojo
     */
    public static boolean obligatorio(ComboBoxBase<?> campo) {
        boolean vacio = campo.getValue() == null;
        marcarError(campo, vacio);
        return !vacio;
    }

    /**
     * Quita la marca de error en cuanto el usuario modifica alguno de los campos.
     *
     * @param campos campos del formulario
     */
    public static void limpiarAlEditar(Control... campos) {
        for (Control campo : campos) {
            if (campo instanceof TextInputControl texto) {
                texto.textProperty().addListener((obs, antes, ahora) -> marcarError(campo, false));
            } else if (campo instanceof ComboBoxBase<?> selector) {
                selector.valueProperty().addListener((obs, antes, ahora) -> marcarError(campo, false));
            }
        }
    }

    /**
     * @param campo  campo de texto
     * @param maximo número máximo de caracteres permitidos
     */
    public static void limitarLongitud(TextInputControl campo, int maximo) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().length() <= maximo ? cambio : null));
    }

    /**
     * Solo permite escribir dígitos, puntos y comas.
     *
     * @param campo campo de importe
     */
    public static void soloImporte(TextInputControl campo) {
        campo.setTextFormatter(new TextFormatter<String>(cambio ->
                IMPORTE.matcher(cambio.getControlNewText()).matches() ? cambio : null));
    }
}
