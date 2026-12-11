package com.tracker.controller;

import com.tracker.db.DatosException;
import com.tracker.model.Empresa;
import com.tracker.model.Entrevista;
import com.tracker.model.Nota;
import com.tracker.model.Oferta;
import com.tracker.service.NotaService;
import com.tracker.service.Servicios;
import com.tracker.service.ValidacionException;
import com.tracker.util.Alertas;
import com.tracker.util.Formatos;
import com.tracker.util.Navegador;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.List;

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
    private Tab tabEntrevistas;
    @FXML
    private Tab tabNotas;
    @FXML
    private TextArea txtNota;
    @FXML
    private Label lblNuevaNota;
    @FXML
    private Label lblContador;
    @FXML
    private Button btnGuardarNota;
    @FXML
    private Button btnCancelarNota;
    @FXML
    private ListView<Nota> listaNotas;
    @FXML
    private Button btnEditarNota;
    @FXML
    private Button btnEliminarNota;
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
    private final ObservableList<Nota> notas = FXCollections.observableArrayList();
    private final ObjectProperty<Nota> notaEnEdicion = new SimpleObjectProperty<>();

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
        prepararNotas();
    }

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
        cargarNotas();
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
        lblNotas.setText(oferta.getNumNotas() == 1 ? "1 nota" : oferta.getNumNotas() + " notas");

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
            tabEntrevistas.setText("Entrevistas (" + entrevistas.size() + ")");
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

    private void prepararNotas() {
        listaNotas.setItems(notas);
        listaNotas.setCellFactory(lista -> new ListCell<>() {
            private final Label fecha = new Label();
            private final Label texto = new Label();
            private final VBox caja = new VBox(4, fecha, texto);

            {
                fecha.getStyleClass().add("nota-fecha");
                texto.getStyleClass().add("nota-texto");
                texto.setWrapText(true);
                texto.maxWidthProperty().bind(lista.widthProperty().subtract(40));
            }

            @Override
            protected void updateItem(Nota nota, boolean vacia) {
                super.updateItem(nota, vacia);
                if (vacia || nota == null) {
                    setGraphic(null);
                    setAccessibleText(null);
                } else {
                    fecha.setText(Formatos.fechaHora(nota.getFecha()));
                    texto.setText(nota.getTexto());
                    setGraphic(caja);
                    setAccessibleText("Nota del " + Formatos.fechaHora(nota.getFecha()) + ": " + nota.getTexto());
                }
            }
        });

        tabNotas.textProperty().bind(Bindings.createStringBinding(
                () -> "Notas (" + notas.size() + ")", notas));
        lblContador.textProperty().bind(Bindings.createStringBinding(
                () -> txtNota.getLength() + " / " + NotaService.LONGITUD_MAXIMA,
                txtNota.lengthProperty()));
        txtNota.textProperty().addListener((obs, anterior, texto) -> {
            if (texto != null && texto.length() > NotaService.LONGITUD_MAXIMA) {
                txtNota.setText(texto.substring(0, NotaService.LONGITUD_MAXIMA));
            }
        });
        lblNuevaNota.textProperty().bind(Bindings.when(notaEnEdicion.isNull())
                .then("_Nueva nota").otherwise("_Editando nota"));
        btnGuardarNota.textProperty().bind(Bindings.when(notaEnEdicion.isNull())
                .then("Añadir nota").otherwise("Guardar cambios"));
        btnGuardarNota.disableProperty().bind(Bindings.createBooleanBinding(
                () -> txtNota.getText() == null || txtNota.getText().isBlank(), txtNota.textProperty()));
        btnCancelarNota.visibleProperty().bind(notaEnEdicion.isNotNull());
        btnCancelarNota.managedProperty().bind(btnCancelarNota.visibleProperty());

        var sinSeleccion = listaNotas.getSelectionModel().selectedItemProperty().isNull();
        btnEditarNota.disableProperty().bind(sinSeleccion);
        btnEliminarNota.disableProperty().bind(sinSeleccion);

        txtNota.addEventFilter(KeyEvent.KEY_PRESSED, evento -> {
            if (new KeyCodeCombination(KeyCode.ENTER, KeyCombination.SHORTCUT_DOWN).match(evento)) {
                guardarNota();
                evento.consume();
            } else if (evento.getCode() == KeyCode.ESCAPE && notaEnEdicion.get() != null) {
                cancelarEdicionNota();
                evento.consume();
            }
        });
        listaNotas.setOnKeyPressed(evento -> {
            if (evento.getCode() == KeyCode.ENTER) {
                editarNota();
            } else if (evento.getCode() == KeyCode.DELETE) {
                eliminarNota();
            }
        });
        listaNotas.setOnMouseClicked(evento -> {
            if (evento.getButton() == MouseButton.PRIMARY && evento.getClickCount() == 2) {
                editarNota();
            }
        });
    }

    private void cargarNotas() {
        try {
            notas.setAll(Servicios.notas().listarPorOferta(oferta.getId()));
        } catch (DatosException e) {
            Alertas.error("No se pudieron cargar las notas", e.getMessage());
        }
    }

    @FXML
    private void guardarNota() {
        if (oferta == null || btnGuardarNota.isDisabled()) {
            return;
        }
        try {
            Nota editando = notaEnEdicion.get();
            if (editando == null) {
                Servicios.notas().crear(oferta.getId(), txtNota.getText());
            } else {
                Servicios.notas().editar(editando.getId(), txtNota.getText());
            }
            cancelarEdicionNota();
            cargarNotas();
            lblNotas.setText(notas.size() == 1 ? "1 nota" : notas.size() + " notas");
        } catch (ValidacionException | DatosException e) {
            Alertas.error("No se pudo guardar la nota", e.getMessage());
        }
    }

    @FXML
    private void cancelarEdicionNota() {
        notaEnEdicion.set(null);
        txtNota.clear();
    }

    @FXML
    private void editarNota() {
        Nota seleccionada = listaNotas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            notaEnEdicion.set(seleccionada);
            txtNota.setText(seleccionada.getTexto());
            txtNota.requestFocus();
            txtNota.positionCaret(txtNota.getLength());
        }
    }

    @FXML
    private void eliminarNota() {
        Nota seleccionada = listaNotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null || !Alertas.confirmar("¿Eliminar la nota seleccionada?",
                "Esta acción no se puede deshacer.")) {
            return;
        }
        try {
            Servicios.notas().borrar(seleccionada.getId());
            if (seleccionada.equals(notaEnEdicion.get())) {
                cancelarEdicionNota();
            }
            notas.remove(seleccionada);
            lblNotas.setText(notas.size() == 1 ? "1 nota" : notas.size() + " notas");
        } catch (ValidacionException | DatosException e) {
            Alertas.error("No se pudo eliminar la nota", e.getMessage());
        }
    }
}
