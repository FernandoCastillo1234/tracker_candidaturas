package com.tracker.controller;

import com.tracker.db.DatosException;
import com.tracker.model.Empresa;
import com.tracker.model.Entrevista;
import com.tracker.model.Oferta;
import com.tracker.service.Servicios;
import com.tracker.service.ValidacionException;
import com.tracker.util.Alertas;
import com.tracker.util.Formatos;
import com.tracker.util.Navegador;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.List;

/**
 * Detalle de una candidatura (HU-11): datos completos, empresa asociada y
 * panel expandible con la gestión de sus entrevistas.
 */
public class OfertaDetalleController {

    private static final List<String> CLASES_ESTADO =
            List.of("estado-pendiente", "estado-entrevista", "estado-rechazado", "estado-aceptado");

    @FXML
    private Label lblTitulo;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblResumen;
    @FXML
    private Label lblFecha;
    @FXML
    private Label lblSalario;
    @FXML
    private Hyperlink lnkEnlace;
    @FXML
    private Label lblDescripcion;
    @FXML
    private Label lblNotas;
    @FXML
    private Label lblEmpresa;
    @FXML
    private Label lblSector;
    @FXML
    private Hyperlink lnkWeb;
    @FXML
    private Label lblRegistro;
    @FXML
    private TitledPane panelEntrevistas;
    @FXML
    private Button btnEditarEntrevista;
    @FXML
    private Button btnEliminarEntrevista;
    @FXML
    private TableView<Entrevista> tablaEntrevistas;
    @FXML
    private TableColumn<Entrevista, LocalDate> colFecha;
    @FXML
    private TableColumn<Entrevista, String> colTipo;
    @FXML
    private TableColumn<Entrevista, String> colResultado;
    @FXML
    private TableColumn<Entrevista, String> colNotas;

    private Oferta oferta;

    @FXML
    private void initialize() {
        colFecha.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getFecha()));
        colFecha.setCellFactory(ColumnasTabla.fecha());
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo()));
        colResultado.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getResultado()));
        colNotas.setCellValueFactory(c -> new ReadOnlyStringWrapper(Formatos.texto(c.getValue().getNotas())));

        btnEditarEntrevista.disableProperty()
                .bind(tablaEntrevistas.getSelectionModel().selectedItemProperty().isNull());
        btnEliminarEntrevista.disableProperty()
                .bind(tablaEntrevistas.getSelectionModel().selectedItemProperty().isNull());
        tablaEntrevistas.setRowFactory(tabla -> {
            TableRow<Entrevista> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getButton() == MouseButton.PRIMARY && evento.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirFormularioEntrevista(fila.getItem());
                }
            });
            return fila;
        });
        tablaEntrevistas.setOnKeyPressed(evento -> {
            if (evento.getCode() == KeyCode.ENTER) {
                editarEntrevista();
            } else if (evento.getCode() == KeyCode.DELETE) {
                eliminarEntrevista();
            }
        });
    }

    /**
     * Carga la candidatura indicada con su empresa y sus entrevistas.
     *
     * @param idOferta identificador de la candidatura
     */
    public void cargar(int idOferta) {
        try {
            oferta = Servicios.ofertas().buscarPorId(idOferta).orElse(null);
        } catch (DatosException e) {
            Alertas.error("No se pudo cargar la candidatura", e.getMessage());
            return;
        }
        if (oferta == null) {
            Alertas.error("Candidatura no encontrada", "Puede que se haya eliminado.");
            return;
        }
        mostrarOferta();
        cargarEntrevistas();
    }

    @FXML
    private void volver() {
        Navegador.mostrar("ofertas.fxml");
    }

    @FXML
    private void editarOferta() {
        if (oferta == null) {
            return;
        }
        OfertaFormController formulario = Navegador.abrirDialogo("oferta-form.fxml", "Editar candidatura",
                (OfertaFormController c) -> c.setOferta(oferta));
        if (formulario != null && formulario.isGuardado()) {
            cargar(oferta.getId());
        }
    }

    @FXML
    private void nuevaEntrevista() {
        abrirFormularioEntrevista(null);
    }

    @FXML
    private void editarEntrevista() {
        Entrevista seleccionada = tablaEntrevistas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            abrirFormularioEntrevista(seleccionada);
        }
    }

    @FXML
    private void eliminarEntrevista() {
        Entrevista seleccionada = tablaEntrevistas.getSelectionModel().getSelectedItem();
        if (seleccionada == null || !Alertas.confirmar("¿Eliminar la entrevista del "
                + Formatos.fecha(seleccionada.getFecha()) + "?", "Esta acción no se puede deshacer.")) {
            return;
        }
        try {
            Servicios.entrevistas().borrar(seleccionada.getId());
            cargar(oferta.getId());
        } catch (ValidacionException | DatosException e) {
            Alertas.error("No se pudo eliminar la entrevista", e.getMessage());
        }
    }

    @FXML
    private void abrirEnlace() {
        abrirNavegador(oferta.getEnlace());
    }

    @FXML
    private void abrirWeb() {
        abrirNavegador(oferta.getEmpresa().getWeb());
    }

    private void abrirFormularioEntrevista(Entrevista entrevista) {
        if (oferta == null) {
            return;
        }
        String titulo = entrevista == null ? "Nueva entrevista" : "Editar entrevista";
        EntrevistaFormController formulario = Navegador.abrirDialogo("entrevista-form.fxml", titulo,
                (EntrevistaFormController c) -> c.setDatos(oferta, entrevista));
        if (formulario != null && formulario.isGuardado()) {
            cargar(oferta.getId());
        }
    }

    private void mostrarOferta() {
        lblTitulo.setText(oferta.getTitulo());
        lblEstado.setText(oferta.getEstado().getValor().toUpperCase());
        lblEstado.getStyleClass().removeAll(CLASES_ESTADO);
        lblEstado.getStyleClass().add("estado-" + oferta.getEstado().getValor());
        lblResumen.setText("en " + oferta.getNombreEmpresa());
        lblFecha.setText(Formatos.fecha(oferta.getFechaPostulacion()));
        lblSalario.setText(Formatos.salario(oferta.getSalario()));
        mostrarEnlace(lnkEnlace, oferta.getEnlace());
        lblDescripcion.setText(Formatos.texto(oferta.getDescripcion()));
        lblNotas.setText(Formatos.texto(oferta.getNotas()));

        Empresa empresa = oferta.getEmpresa();
        lblEmpresa.setText(empresa.getNombre());
        lblSector.setText(Formatos.texto(empresa.getSector()));
        mostrarEnlace(lnkWeb, empresa.getWeb());
        lblRegistro.setText(Formatos.fecha(empresa.getFechaRegistro()));
    }

    private void cargarEntrevistas() {
        try {
            List<Entrevista> entrevistas = Servicios.entrevistas().listarPorOferta(oferta.getId());
            tablaEntrevistas.setItems(FXCollections.observableArrayList(entrevistas));
            panelEntrevistas.setText("Entrevistas (" + entrevistas.size() + ")");
        } catch (DatosException e) {
            Alertas.error("No se pudieron cargar las entrevistas", e.getMessage());
        }
    }

    private static void mostrarEnlace(Hyperlink enlace, String url) {
        boolean hayUrl = url != null && !url.isBlank();
        enlace.setText(hayUrl ? url : "—");
        enlace.setDisable(!hayUrl);
    }

    private static void abrirNavegador(String url) {
        if (url == null || url.isBlank()) {
            return;
        }
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                Alertas.info("Enlace", url);
            }
        } catch (IOException | URISyntaxException e) {
            Alertas.error("No se pudo abrir el enlace", e.getMessage());
        }
    }
}
