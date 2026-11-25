package com.tracker.controller;

import com.tracker.util.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

/**
 * Controlador de la ventana principal: gestiona la cabecera de navegación y
 * carga cada sección en la zona central.
 */
public class MainController {

    private static final String CLASE_ACTIVA = "nav-activo";

    @FXML
    private StackPane contenido;
    @FXML
    private Button btnOfertas;
    @FXML
    private Button btnEmpresas;

    @FXML
    private void initialize() {
        Navegador.setContenedor(contenido);
        mostrarOfertas();
    }

    @FXML
    private void mostrarOfertas() {
        marcarActivo(btnOfertas);
        Navegador.mostrar("ofertas.fxml");
    }

    @FXML
    private void mostrarEmpresas() {
        marcarActivo(btnEmpresas);
        Navegador.mostrar("empresas.fxml");
    }

    private void marcarActivo(Button activo) {
        btnOfertas.getStyleClass().remove(CLASE_ACTIVA);
        btnEmpresas.getStyleClass().remove(CLASE_ACTIVA);
        activo.getStyleClass().add(CLASE_ACTIVA);
    }
}
