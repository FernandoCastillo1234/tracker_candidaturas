package com.tracker.controller;

import com.tracker.db.DatosException;
import com.tracker.model.Contacto;
import com.tracker.model.Empresa;
import com.tracker.service.Servicios;
import com.tracker.service.ValidacionException;
import com.tracker.service.Validaciones;
import com.tracker.util.CamposFormulario;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ContactoFormController {

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtNombre;
    @FXML
    private ComboBox<Empresa> cmbEmpresa;
    @FXML
    private TextField txtCargo;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtLinkedin;
    @FXML
    private Label lblError;

    private Contacto contacto;
    private boolean guardado;

    @FXML
    private void initialize() {
        CamposFormulario.limitarLongitud(txtNombre, 100);
        CamposFormulario.limitarLongitud(txtCargo, 100);
        CamposFormulario.limitarLongitud(txtEmail, 150);
        CamposFormulario.limitarLongitud(txtTelefono, 30);
        CamposFormulario.limitarLongitud(txtLinkedin, 255);
        CamposFormulario.limpiarAlEditar(txtNombre, txtEmail, txtTelefono, txtLinkedin, cmbEmpresa);
    }

    public void preparar(ObservableList<Empresa> empresas, Contacto contacto, Empresa empresaPorDefecto) {
        this.contacto = contacto;
        cmbEmpresa.setItems(empresas);
        if (contacto == null) {
            cmbEmpresa.setValue(empresaPorDefecto);
            return;
        }
        lblTitulo.setText("Editar contacto");
        txtNombre.setText(contacto.getNombre());
        cmbEmpresa.setValue(empresas.stream()
                .filter(e -> e.getId() == contacto.getEmpresa().getId()).findFirst().orElse(null));
        txtCargo.setText(contacto.getCargo());
        txtEmail.setText(contacto.getEmail());
        txtTelefono.setText(contacto.getTelefono());
        txtLinkedin.setText(contacto.getLinkedin());
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void guardar() {
        CamposFormulario.obligatorio(txtNombre);
        CamposFormulario.obligatorio(cmbEmpresa);
        String email = txtEmail.getText();
        String telefono = txtTelefono.getText();
        String linkedin = txtLinkedin.getText();
        boolean sinMedioContacto = Validaciones.estaVacio(email) && Validaciones.estaVacio(telefono);
        CamposFormulario.marcarError(txtEmail,
                sinMedioContacto || (!Validaciones.estaVacio(email) && !Validaciones.esEmail(email)));
        CamposFormulario.marcarError(txtTelefono,
                sinMedioContacto || (!Validaciones.estaVacio(telefono) && !Validaciones.esTelefono(telefono)));
        CamposFormulario.marcarError(txtLinkedin, !Validaciones.estaVacio(linkedin) && !Validaciones.esUrl(linkedin));

        Contacto datos = new Contacto();
        datos.setId(contacto == null ? 0 : contacto.getId());
        datos.setNombre(txtNombre.getText());
        datos.setEmpresa(cmbEmpresa.getValue());
        datos.setCargo(textoOpcional(txtCargo.getText()));
        datos.setEmail(textoOpcional(txtEmail.getText()));
        datos.setTelefono(textoOpcional(txtTelefono.getText()));
        datos.setLinkedin(textoOpcional(linkedin));
        try {
            Servicios.contactos().guardar(datos);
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
