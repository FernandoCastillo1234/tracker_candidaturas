package com.tracker.controller;

import com.tracker.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;

public class MainController {

    @FXML
    private StackPane contenido;
    @FXML
    private ToggleGroup grupoSecciones;
    @FXML
    private ToggleButton btnOfertas;
    @FXML
    private ToggleButton btnEmpresas;
    @FXML
    private ToggleButton btnContactos;
    @FXML
    private ToggleButton btnEstadisticas;
    @FXML
    private Label lblSeccion;

    @FXML
    private void initialize() {
        Navegador.setContenedor(contenido);
        grupoSecciones.selectedToggleProperty().addListener((obs, anterior, actual) -> {
            if (actual == null) {
                anterior.setSelected(true);
            }
        });
        lblSeccion.textProperty().bind(Navegador.seccionActualProperty());
        contenido.sceneProperty().addListener((obs, anterior, escena) -> {
            if (escena != null) {
                registrarAtajos();
            }
        });
        mostrarOfertas();
    }

    private void registrarAtajos() {
        var atajos = contenido.getScene().getAccelerators();
        atajos.put(new KeyCodeCombination(KeyCode.DIGIT1, KeyCombination.SHORTCUT_DOWN), this::mostrarOfertas);
        atajos.put(new KeyCodeCombination(KeyCode.DIGIT2, KeyCombination.SHORTCUT_DOWN), this::mostrarEmpresas);
        atajos.put(new KeyCodeCombination(KeyCode.DIGIT3, KeyCombination.SHORTCUT_DOWN), this::mostrarContactos);
        atajos.put(new KeyCodeCombination(KeyCode.DIGIT4, KeyCombination.SHORTCUT_DOWN), this::mostrarEstadisticas);
    }

    @FXML
    private void mostrarOfertas() {
        abrir(btnOfertas, "ofertas.fxml", "Ofertas");
    }

    @FXML
    private void mostrarEmpresas() {
        abrir(btnEmpresas, "empresas.fxml", "Empresas");
    }

    @FXML
    private void mostrarContactos() {
        abrir(btnContactos, "contactos.fxml", "Contactos");
    }

    @FXML
    private void mostrarEstadisticas() {
        abrir(btnEstadisticas, "estadisticas.fxml", "Estadísticas");
    }

    private void abrir(ToggleButton boton, String vista, String seccion) {
        boton.setSelected(true);
        Navegador.mostrar(vista);
        Navegador.setSeccionActual(seccion);
    }
}
