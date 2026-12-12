package com.tracker.controller;

import com.tracker.db.DatosException;
import com.tracker.model.Empresa;
import com.tracker.model.EstadoOferta;
import com.tracker.model.FiltroOferta;
import com.tracker.model.Oferta;
import com.tracker.service.OfertaService;
import com.tracker.service.ResultadoImportacion;
import com.tracker.service.Servicios;
import com.tracker.service.ValidacionException;
import com.tracker.util.Alertas;
import com.tracker.util.CamposFormulario;
import com.tracker.util.Formatos;
import com.tracker.util.Navegador;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseButton;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class OfertasController {

    @FXML
    private Label lblTotal;
    @FXML
    private TextField txtTitulo;
    @FXML
    private ComboBox<Empresa> cmbEmpresa;
    @FXML
    private ComboBox<EstadoOferta> cmbEstado;
    @FXML
    private TextField txtSalarioMin;
    @FXML
    private TextField txtSalarioMax;
    @FXML
    private DatePicker dpDesde;
    @FXML
    private DatePicker dpHasta;
    @FXML
    private Label lblErrorFiltro;
    @FXML
    private Button btnDetalle;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private TableView<Oferta> tablaOfertas;
    @FXML
    private TableColumn<Oferta, String> colTitulo;
    @FXML
    private TableColumn<Oferta, String> colEmpresa;
    @FXML
    private TableColumn<Oferta, EstadoOferta> colEstado;
    @FXML
    private TableColumn<Oferta, LocalDate> colFecha;
    @FXML
    private TableColumn<Oferta, Double> colSalario;
    @FXML
    private TableColumn<Oferta, Integer> colEntrevistas;

    private final OfertaService servicio = Servicios.ofertas();

    @FXML
    private void initialize() {
        tablaOfertas.sceneProperty().addListener((obs, anterior, escena) -> {
            if (escena != null) {
                escena.getAccelerators().put(new KeyCodeCombination(KeyCode.N, KeyCombination.SHORTCUT_DOWN),
                        this::nuevaOferta);
            }
        });
        colTitulo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTitulo()));
        colEmpresa.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombreEmpresa()));
        colEstado.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEstado()));
        colEstado.setCellFactory(columna -> new CeldaEstado<>());
        colEstado.setOnEditCommit(evento -> cambiarEstado(evento.getRowValue(), evento.getNewValue()));
        colFecha.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getFechaPostulacion()));
        colFecha.setCellFactory(ColumnasTabla.fecha());
        colSalario.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getSalario()));
        colSalario.setCellFactory(ColumnasTabla.salario());
        colEntrevistas.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getNumEntrevistas()));

        cmbEstado.getItems().setAll(EstadoOferta.values());
        btnDetalle.disableProperty().bind(tablaOfertas.getSelectionModel().selectedItemProperty().isNull());
        btnEditar.disableProperty().bind(tablaOfertas.getSelectionModel().selectedItemProperty().isNull());
        tablaOfertas.setRowFactory(tabla -> {
            TableRow<Oferta> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getButton() == MouseButton.PRIMARY && evento.getClickCount() == 2
                        && !fila.isEmpty() && tablaOfertas.getEditingCell() == null) {
                    verDetalle();
                }
            });
            return fila;
        });
        tablaOfertas.setOnKeyPressed(evento -> {
            if (tablaOfertas.getEditingCell() != null) {
                return;
            }
            if (evento.getCode() == KeyCode.ENTER) {
                verDetalle();
            } else if (evento.getCode() == KeyCode.DELETE) {
                eliminarOferta();
            }
        });
        CamposFormulario.soloImporte(txtSalarioMin);
        CamposFormulario.soloImporte(txtSalarioMax);
        btnEliminar.disableProperty().bind(tablaOfertas.getSelectionModel().selectedItemProperty().isNull());

        cargarEmpresas();
        buscar();
    }

    @FXML
    private void buscar() {
        lblErrorFiltro.setText("");
        try {
            List<Oferta> ofertas = servicio.buscar(leerFiltro());
            tablaOfertas.setItems(FXCollections.observableArrayList(ofertas));
            lblTotal.setText(ofertas.size() + (ofertas.size() == 1 ? " candidatura" : " candidaturas"));
        } catch (ValidacionException e) {
            lblErrorFiltro.setText(String.join(" · ", e.getErrores()));
        } catch (DatosException e) {
            Alertas.error("No se pudieron cargar las candidaturas", e.getMessage());
        }
    }

    @FXML
    private void limpiarFiltros() {
        txtTitulo.clear();
        cmbEmpresa.setValue(null);
        cmbEstado.setValue(null);
        txtSalarioMin.clear();
        txtSalarioMax.clear();
        dpDesde.setValue(null);
        dpHasta.setValue(null);
        buscar();
    }

    @FXML
    private void verDetalle() {
        Oferta seleccionada = tablaOfertas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            Navegador.mostrar("oferta-detalle.fxml",
                    (OfertaDetalleController c) -> c.cargar(seleccionada.getId()));
        }
    }

    @FXML
    private void nuevaOferta() {
        abrirFormulario(null);
    }

    @FXML
    private void editarOferta() {
        Oferta seleccionada = tablaOfertas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            abrirFormulario(seleccionada);
        }
    }

    @FXML
    private void eliminarOferta() {
        Oferta seleccionada = tablaOfertas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        String aviso = seleccionada.getNumEntrevistas() == 0
                ? "Esta acción no se puede deshacer."
                : "También se borrarán sus " + seleccionada.getNumEntrevistas() + " entrevistas.";
        if (!Alertas.confirmar("¿Eliminar la candidatura \"" + seleccionada.getTitulo() + "\"?", aviso)) {
            return;
        }
        try {
            servicio.borrar(seleccionada.getId());
            buscar();
        } catch (ValidacionException | DatosException e) {
            Alertas.error("No se pudo eliminar la candidatura", e.getMessage());
        }
    }

    @FXML
    private void importarCsv() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Importar candidaturas desde CSV");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos CSV", "*.csv", "*.txt"));
        selector.setInitialDirectory(new File(System.getProperty("user.dir")));
        File archivo = selector.showOpenDialog(tablaOfertas.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        try {
            ResultadoImportacion resultado = servicio.importarCsv(archivo.toPath());
            StringBuilder detalle = new StringBuilder()
                    .append("Importadas: ").append(resultado.importadas())
                    .append("\nYa existían: ").append(resultado.duplicadas());
            if (!resultado.errores().isEmpty()) {
                detalle.append("\n\nLíneas con errores:\n").append(String.join("\n", resultado.errores()));
            }
            Alertas.info("Importación terminada", detalle.toString());
            cargarEmpresas();
            buscar();
        } catch (ValidacionException | DatosException e) {
            Alertas.error("No se pudo importar el archivo", e.getMessage());
        }
    }

    private void cambiarEstado(Oferta oferta, EstadoOferta nuevo) {
        if (nuevo == null || nuevo == oferta.getEstado()) {
            return;
        }
        try {
            servicio.cambiarEstado(oferta.getId(), nuevo);
            oferta.setEstado(nuevo);
        } catch (ValidacionException | DatosException e) {
            Alertas.error("No se pudo cambiar el estado", e.getMessage());
        }
        tablaOfertas.refresh();
    }

    private void abrirFormulario(Oferta oferta) {
        String titulo = oferta == null ? "Nueva candidatura" : "Editar candidatura";
        OfertaFormController formulario = Navegador.abrirDialogo("oferta-form.fxml", titulo,
                (OfertaFormController c) -> c.setOferta(oferta));
        if (formulario != null && formulario.isGuardado()) {
            cargarEmpresas();
            buscar();
        }
    }

    private void cargarEmpresas() {
        try {
            Empresa seleccionada = cmbEmpresa.getValue();
            cmbEmpresa.getItems().setAll(Servicios.empresas().listar());
            cmbEmpresa.setValue(seleccionada);
        } catch (DatosException e) {
            Alertas.error("No se pudieron cargar las empresas", e.getMessage());
        }
    }

    private FiltroOferta leerFiltro() {
        return new FiltroOferta()
                .setTexto(txtTitulo.getText())
                .setIdEmpresa(cmbEmpresa.getValue() == null ? null : cmbEmpresa.getValue().getId())
                .setEstado(cmbEstado.getValue())
                .setSalarioMin(leerSalario(txtSalarioMin, "mínimo"))
                .setSalarioMax(leerSalario(txtSalarioMax, "máximo"))
                .setFechaDesde(dpDesde.getValue())
                .setFechaHasta(dpHasta.getValue());
    }

    private static Double leerSalario(TextField campo, String nombre) {
        try {
            return Formatos.numero(campo.getText());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El salario " + nombre + " debe ser un número");
        }
    }
}
