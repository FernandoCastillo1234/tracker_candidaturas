package com.tracker.controller;

import com.tracker.db.DatosException;
import com.tracker.model.Contacto;
import com.tracker.model.Empresa;
import com.tracker.service.ContactoService;
import com.tracker.service.Servicios;
import com.tracker.service.ValidacionException;
import com.tracker.util.Alertas;
import com.tracker.util.Formatos;
import com.tracker.util.Navegador;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseButton;

import java.util.function.Predicate;

public class ContactosController {

    @FXML
    private Label lblTotal;
    @FXML
    private Button btnNuevo;
    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<Empresa> cmbEmpresa;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private TableView<Contacto> tablaContactos;
    @FXML
    private TableColumn<Contacto, String> colNombre;
    @FXML
    private TableColumn<Contacto, String> colCargo;
    @FXML
    private TableColumn<Contacto, String> colEmpresa;
    @FXML
    private TableColumn<Contacto, String> colEmail;
    @FXML
    private TableColumn<Contacto, String> colTelefono;
    @FXML
    private TableColumn<Contacto, String> colLinkedin;

    private final ContactoService servicio = Servicios.contactos();
    private final ObservableList<Contacto> contactos = FXCollections.observableArrayList();
    private final ObservableList<Empresa> empresas = FXCollections.observableArrayList();
    private final FilteredList<Contacto> filtrados = new FilteredList<>(contactos);

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombre()));
        colCargo.setCellValueFactory(c -> new ReadOnlyStringWrapper(Formatos.texto(c.getValue().getCargo())));
        colEmpresa.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombreEmpresa()));
        colEmail.setCellValueFactory(c -> new ReadOnlyStringWrapper(Formatos.texto(c.getValue().getEmail())));
        colTelefono.setCellValueFactory(c -> new ReadOnlyStringWrapper(Formatos.texto(c.getValue().getTelefono())));
        colLinkedin.setCellValueFactory(c -> new ReadOnlyStringWrapper(Formatos.texto(c.getValue().getLinkedin())));

        SortedList<Contacto> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaContactos.comparatorProperty());
        tablaContactos.setItems(ordenados);

        cmbEmpresa.setItems(empresas);
        filtrados.predicateProperty().bind(Bindings.createObjectBinding(this::filtro,
                txtBuscar.textProperty(), cmbEmpresa.valueProperty()));

        lblTotal.textProperty().bind(Bindings.createStringBinding(
                () -> filtrados.size() + (filtrados.size() == 1 ? " contacto" : " contactos")
                        + (filtrados.size() == contactos.size() ? "" : " de " + contactos.size()),
                filtrados, contactos));

        var sinSeleccion = tablaContactos.getSelectionModel().selectedItemProperty().isNull();
        btnEditar.disableProperty().bind(sinSeleccion);
        btnEliminar.disableProperty().bind(sinSeleccion);
        btnNuevo.disableProperty().bind(Bindings.isEmpty(empresas));

        tablaContactos.setRowFactory(tabla -> {
            TableRow<Contacto> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getButton() == MouseButton.PRIMARY && evento.getClickCount() == 2 && !fila.isEmpty()) {
                    abrirFormulario(fila.getItem());
                }
            });
            return fila;
        });
        tablaContactos.setOnKeyPressed(evento -> {
            if (evento.getCode() == KeyCode.ENTER) {
                editarContacto();
            } else if (evento.getCode() == KeyCode.DELETE) {
                eliminarContacto();
            }
        });
        tablaContactos.sceneProperty().addListener((obs, anterior, escena) -> {
            if (escena != null) {
                escena.getAccelerators().put(new KeyCodeCombination(KeyCode.N, KeyCombination.SHORTCUT_DOWN),
                        this::nuevoContacto);
            }
        });

        cargar();
    }

    private Predicate<Contacto> filtro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        Empresa empresa = cmbEmpresa.getValue();
        return contacto -> (empresa == null || contacto.getEmpresa().getId() == empresa.getId())
                && (texto.isEmpty()
                || contiene(contacto.getNombre(), texto)
                || contiene(contacto.getCargo(), texto)
                || contiene(contacto.getEmail(), texto));
    }

    private static boolean contiene(String valor, String texto) {
        return valor != null && valor.toLowerCase().contains(texto);
    }

    @FXML
    private void limpiarFiltros() {
        txtBuscar.clear();
        cmbEmpresa.setValue(null);
    }

    @FXML
    private void nuevoContacto() {
        if (empresas.isEmpty()) {
            Alertas.error("No hay empresas", "Crea antes una empresa para poder asociarle contactos.");
            return;
        }
        abrirFormulario(null);
    }

    @FXML
    private void editarContacto() {
        Contacto seleccionado = tablaContactos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void eliminarContacto() {
        Contacto seleccionado = tablaContactos.getSelectionModel().getSelectedItem();
        if (seleccionado == null || !Alertas.confirmar("¿Eliminar el contacto " + seleccionado.getNombre() + "?",
                "Esta acción no se puede deshacer.")) {
            return;
        }
        try {
            servicio.borrar(seleccionado.getId());
            contactos.remove(seleccionado);
        } catch (ValidacionException | DatosException e) {
            Alertas.error("No se pudo eliminar el contacto", e.getMessage());
        }
    }

    private void abrirFormulario(Contacto contacto) {
        String titulo = contacto == null ? "Nuevo contacto" : "Editar contacto";
        ContactoFormController formulario = Navegador.abrirDialogo("contacto-form.fxml", titulo,
                (ContactoFormController c) -> c.preparar(empresas, contacto, cmbEmpresa.getValue()));
        if (formulario != null && formulario.isGuardado()) {
            cargar();
        }
    }

    private void cargar() {
        try {
            Empresa filtroEmpresa = cmbEmpresa.getValue();
            empresas.setAll(Servicios.empresas().listar());
            if (filtroEmpresa != null) {
                cmbEmpresa.setValue(empresas.stream()
                        .filter(e -> e.getId() == filtroEmpresa.getId()).findFirst().orElse(null));
            }
            contactos.setAll(servicio.buscar(null, null));
        } catch (DatosException e) {
            Alertas.error("No se pudieron cargar los contactos", e.getMessage());
        }
    }
}
