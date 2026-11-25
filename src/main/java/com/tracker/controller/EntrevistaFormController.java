package com.tracker.controller;

import com.tracker.db.DatosException;
import com.tracker.model.Entrevista;
import com.tracker.model.EstadoOferta;
import com.tracker.model.Oferta;
import com.tracker.service.Servicios;
import com.tracker.service.ValidacionException;
import com.tracker.util.CamposFormulario;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * Formulario modal de alta y edición de entrevistas de una candidatura.
 */
public class EntrevistaFormController {

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblOferta;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private ComboBox<String> cmbResultado;
    @FXML
    private TextArea txtNotas;
    @FXML
    private Label lblError;

    private Oferta oferta;
    private Entrevista entrevista;
    private boolean guardado;

    @FXML
    private void initialize() {
        cmbTipo.getItems().setAll(Entrevista.TIPOS);
        cmbResultado.getItems().setAll(Entrevista.RESULTADOS);
        cmbResultado.setValue("pendiente");
        dpFecha.setValue(LocalDate.now());
        CamposFormulario.limpiarAlEditar(dpFecha, cmbTipo, cmbResultado);
    }

    /**
     * @param oferta     candidatura a la que pertenece la entrevista
     * @param entrevista entrevista a editar o {@code null} para crear una nueva
     */
    public void setDatos(Oferta oferta, Entrevista entrevista) {
        this.oferta = oferta;
        this.entrevista = entrevista;
        String aviso = entrevista == null && oferta.getEstado() == EstadoOferta.PENDIENTE
                ? "\nAl guardarla, la candidatura pasará a estado «entrevista»."
                : "";
        lblOferta.setText(oferta.getTitulo() + " · " + oferta.getNombreEmpresa() + aviso);
        if (entrevista != null) {
            lblTitulo.setText("Editar entrevista");
            dpFecha.setValue(entrevista.getFecha());
            cmbTipo.setValue(entrevista.getTipo());
            cmbResultado.setValue(entrevista.getResultado());
            txtNotas.setText(entrevista.getNotas());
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
        CamposFormulario.obligatorio(dpFecha);
        CamposFormulario.obligatorio(cmbTipo);
        CamposFormulario.obligatorio(cmbResultado);

        Entrevista datos = new Entrevista();
        datos.setId(entrevista == null ? 0 : entrevista.getId());
        datos.setIdOferta(oferta.getId());
        datos.setFecha(dpFecha.getValue());
        datos.setTipo(cmbTipo.getValue());
        datos.setResultado(cmbResultado.getValue());
        String notas = txtNotas.getText();
        datos.setNotas(notas == null || notas.isBlank() ? null : notas.trim());
        try {
            Servicios.entrevistas().guardar(datos);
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
        ((Stage) dpFecha.getScene().getWindow()).close();
    }
}
