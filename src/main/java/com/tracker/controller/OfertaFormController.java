package com.tracker.controller;

import com.tracker.db.DatosException;
import com.tracker.model.Empresa;
import com.tracker.model.EstadoOferta;
import com.tracker.model.Oferta;
import com.tracker.service.Servicios;
import com.tracker.service.ValidacionException;
import com.tracker.service.Validaciones;
import com.tracker.util.CamposFormulario;
import com.tracker.util.Formatos;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * Formulario modal de alta y edición de candidaturas.
 */
public class OfertaFormController {

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtTitulo;
    @FXML
    private ComboBox<Empresa> cmbEmpresa;
    @FXML
    private ComboBox<EstadoOferta> cmbEstado;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private TextField txtSalario;
    @FXML
    private TextField txtEnlace;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private TextArea txtNotas;
    @FXML
    private Label lblError;

    private Oferta oferta;
    private boolean guardado;

    @FXML
    private void initialize() {
        cmbEstado.getItems().setAll(EstadoOferta.values());
        cmbEstado.setValue(EstadoOferta.PENDIENTE);
        dpFecha.setValue(LocalDate.now());
        CamposFormulario.limitarLongitud(txtTitulo, 150);
        CamposFormulario.limitarLongitud(txtEnlace, 255);
        CamposFormulario.soloImporte(txtSalario);
        CamposFormulario.limpiarAlEditar(txtTitulo, cmbEmpresa, cmbEstado, dpFecha, txtSalario, txtEnlace);
        try {
            cmbEmpresa.getItems().setAll(Servicios.empresas().listar());
        } catch (DatosException e) {
            lblError.setText(e.getMessage());
        }
    }

    /**
     * Prepara el formulario para editar una candidatura o, si es {@code null}, para crear una nueva.
     *
     * @param oferta candidatura a editar o {@code null}
     */
    public void setOferta(Oferta oferta) {
        this.oferta = oferta;
        if (oferta == null) {
            return;
        }
        lblTitulo.setText("Editar candidatura");
        txtTitulo.setText(oferta.getTitulo());
        cmbEmpresa.setValue(cmbEmpresa.getItems().stream()
                .filter(e -> e.getId() == oferta.getEmpresa().getId())
                .findFirst().orElse(null));
        cmbEstado.setValue(oferta.getEstado());
        dpFecha.setValue(oferta.getFechaPostulacion());
        txtSalario.setText(oferta.getSalario() == null ? "" : String.valueOf(oferta.getSalario().longValue()));
        txtEnlace.setText(oferta.getEnlace());
        txtDescripcion.setText(oferta.getDescripcion());
        txtNotas.setText(oferta.getNotas());
    }

    /**
     * @return {@code true} si el usuario guardó los cambios
     */
    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void guardar() {
        CamposFormulario.obligatorio(txtTitulo);
        CamposFormulario.obligatorio(cmbEmpresa);
        CamposFormulario.obligatorio(cmbEstado);
        CamposFormulario.obligatorio(dpFecha);
        String enlace = txtEnlace.getText();
        CamposFormulario.marcarError(txtEnlace, enlace != null && !enlace.isBlank() && !Validaciones.esUrl(enlace));

        Double salario;
        try {
            salario = Formatos.numero(txtSalario.getText());
        } catch (NumberFormatException e) {
            CamposFormulario.marcarError(txtSalario, true);
            lblError.setText("El salario debe ser un número");
            return;
        }

        Oferta datos = new Oferta();
        datos.setId(oferta == null ? 0 : oferta.getId());
        datos.setTitulo(txtTitulo.getText());
        datos.setEmpresa(cmbEmpresa.getValue());
        datos.setEstado(cmbEstado.getValue());
        datos.setFechaPostulacion(dpFecha.getValue());
        datos.setSalario(salario);
        datos.setEnlace(textoOpcional(txtEnlace.getText()));
        datos.setDescripcion(textoOpcional(txtDescripcion.getText()));
        datos.setNotas(textoOpcional(txtNotas.getText()));
        try {
            Servicios.ofertas().guardar(datos);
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
        ((Stage) txtTitulo.getScene().getWindow()).close();
    }

    private static String textoOpcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
