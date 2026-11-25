package com.tracker.controller;

import com.tracker.db.DatosException;
import com.tracker.model.Empresa;
import com.tracker.service.Servicios;
import com.tracker.service.ValidacionException;
import com.tracker.service.Validaciones;
import com.tracker.util.CamposFormulario;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * Formulario modal de alta y edición de empresas.
 */
public class EmpresaFormController {

    private static final String[] SECTORES = {
            "Tecnología", "Consultoría", "Banca", "Telecomunicaciones", "Comercio electrónico", "Administración pública"
    };

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtNombre;
    @FXML
    private ComboBox<String> cmbSector;
    @FXML
    private TextField txtWeb;
    @FXML
    private DatePicker dpFechaRegistro;
    @FXML
    private Label lblError;

    private Empresa empresa;
    private boolean guardado;

    @FXML
    private void initialize() {
        cmbSector.getItems().addAll(SECTORES);
        dpFechaRegistro.setValue(LocalDate.now());
        CamposFormulario.limitarLongitud(txtNombre, 100);
        CamposFormulario.limitarLongitud(txtWeb, 255);
        CamposFormulario.limpiarAlEditar(txtNombre, txtWeb, dpFechaRegistro);
    }

    /**
     * Prepara el formulario para editar una empresa o, si es {@code null}, para crear una nueva.
     *
     * @param empresa empresa a editar o {@code null}
     */
    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
        if (empresa != null) {
            lblTitulo.setText("Editar empresa");
            txtNombre.setText(empresa.getNombre());
            cmbSector.setValue(empresa.getSector());
            txtWeb.setText(empresa.getWeb());
            dpFechaRegistro.setValue(empresa.getFechaRegistro());
        }
    }

    /**
     * @return {@code true} si el usuario guardó los cambios
     */
    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void guardar() {
        CamposFormulario.obligatorio(txtNombre);
        CamposFormulario.obligatorio(dpFechaRegistro);
        String web = txtWeb.getText();
        CamposFormulario.marcarError(txtWeb, web != null && !web.isBlank() && !Validaciones.esUrl(web));

        Empresa datos = new Empresa(
                empresa == null ? 0 : empresa.getId(),
                txtNombre.getText() == null ? null : txtNombre.getText().trim(),
                textoOpcional(cmbSector.getEditor().getText()),
                textoOpcional(txtWeb.getText()),
                dpFechaRegistro.getValue());
        try {
            Servicios.empresas().guardar(datos);
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            lblError.setText(String.join("\n", e.getErrores()));
        } catch (DatosException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtNombre.getScene().getWindow()).close();
    }

    private static String textoOpcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
