package com.tracker.controller;

import com.tracker.db.DatosException;
import com.tracker.model.Empresa;
import com.tracker.model.Oferta;
import com.tracker.service.EmpresaService;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseButton;

import java.time.LocalDate;
import java.util.List;

public class EmpresasController {

    @FXML
    private Label lblTotal;
    @FXML
    private TextField txtBuscar;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private TableView<Empresa> tablaEmpresas;
    @FXML
    private TableColumn<Empresa, String> colNombre;
    @FXML
    private TableColumn<Empresa, String> colSector;
    @FXML
    private TableColumn<Empresa, String> colWeb;
    @FXML
    private TableColumn<Empresa, LocalDate> colFecha;
    @FXML
    private TableColumn<Empresa, Integer> colOfertas;
    @FXML
    private Label lblOfertasEmpresa;
    @FXML
    private TableView<Oferta> tablaOfertas;
    @FXML
    private TableColumn<Oferta, String> colOfTitulo;
    @FXML
    private TableColumn<Oferta, String> colOfEstado;
    @FXML
    private TableColumn<Oferta, LocalDate> colOfFecha;
    @FXML
    private TableColumn<Oferta, Double> colOfSalario;

    private final EmpresaService servicio = Servicios.empresas();

    @FXML
    private void initialize() {
        tablaEmpresas.sceneProperty().addListener((obs, anterior, escena) -> {
            if (escena != null) {
                escena.getAccelerators().put(new KeyCodeCombination(KeyCode.N, KeyCombination.SHORTCUT_DOWN),
                        this::nuevaEmpresa);
            }
        });
        colNombre.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombre()));
        colSector.setCellValueFactory(c -> new ReadOnlyStringWrapper(Formatos.texto(c.getValue().getSector())));
        colWeb.setCellValueFactory(c -> new ReadOnlyStringWrapper(Formatos.texto(c.getValue().getWeb())));
        colFecha.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getFechaRegistro()));
        colFecha.setCellFactory(ColumnasTabla.fecha());
        colOfertas.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getNumOfertas()));

        colOfTitulo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTitulo()));
        colOfEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstado().getValor()));
        colOfFecha.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getFechaPostulacion()));
        colOfFecha.setCellFactory(ColumnasTabla.fecha());
        colOfSalario.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getSalario()));
        colOfSalario.setCellFactory(ColumnasTabla.salario());

        btnEditar.disableProperty().bind(tablaEmpresas.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaEmpresas.getSelectionModel().selectedItemProperty().isNull());

        tablaEmpresas.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, empresa) -> mostrarOfertasDe(empresa));
        tablaEmpresas.setRowFactory(tabla -> {
            TableRow<Empresa> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getButton() == MouseButton.PRIMARY && evento.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirFormulario(fila.getItem());
                }
            });
            return fila;
        });
        tablaEmpresas.setOnKeyPressed(evento -> {
            if (evento.getCode() == KeyCode.ENTER) {
                editarEmpresa();
            } else if (evento.getCode() == KeyCode.DELETE) {
                eliminarEmpresa();
            }
        });

        cargar();
    }

    @FXML
    private void buscar() {
        cargar();
    }

    @FXML
    private void limpiarBusqueda() {
        txtBuscar.clear();
        cargar();
    }

    @FXML
    private void nuevaEmpresa() {
        abrirFormulario(null);
    }

    @FXML
    private void editarEmpresa() {
        Empresa seleccionada = tablaEmpresas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            abrirFormulario(seleccionada);
        }
    }

    @FXML
    private void eliminarEmpresa() {
        Empresa seleccionada = tablaEmpresas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        String aviso = seleccionada.getNumOfertas() == 0
                ? "La empresa no tiene ofertas asociadas."
                : "También se borrarán sus " + seleccionada.getNumOfertas()
                + " ofertas y todas sus entrevistas. Esta acción no se puede deshacer.";
        if (!Alertas.confirmar("¿Eliminar la empresa " + seleccionada.getNombre() + "?", aviso)) {
            return;
        }
        try {
            servicio.borrar(seleccionada.getId());
            cargar();
        } catch (ValidacionException | DatosException e) {
            Alertas.error("No se pudo eliminar la empresa", e.getMessage());
        }
    }

    private void abrirFormulario(Empresa empresa) {
        String titulo = empresa == null ? "Nueva empresa" : "Editar empresa";
        EmpresaFormController formulario = Navegador.abrirDialogo("empresa-form.fxml", titulo,
                (EmpresaFormController c) -> c.setEmpresa(empresa));
        if (formulario != null && formulario.isGuardado()) {
            cargar();
        }
    }

    private void cargar() {
        try {
            List<Empresa> empresas = servicio.buscar(txtBuscar.getText());
            tablaEmpresas.setItems(FXCollections.observableArrayList(empresas));
            lblTotal.setText(empresas.size() + (empresas.size() == 1 ? " empresa" : " empresas"));
        } catch (DatosException e) {
            Alertas.error("No se pudieron cargar las empresas", e.getMessage());
        }
    }

    private void mostrarOfertasDe(Empresa empresa) {
        if (empresa == null) {
            lblOfertasEmpresa.setText("Selecciona una empresa para ver sus ofertas");
            tablaOfertas.getItems().clear();
            return;
        }
        try {
            lblOfertasEmpresa.setText("Ofertas de " + empresa.getNombre());
            tablaOfertas.setItems(FXCollections.observableArrayList(servicio.ofertasDe(empresa.getId())));
        } catch (DatosException e) {
            Alertas.error("No se pudieron cargar las ofertas", e.getMessage());
        }
    }
}
