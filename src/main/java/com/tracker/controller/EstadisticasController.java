package com.tracker.controller;

import com.tracker.db.DatosException;
import com.tracker.model.EstadoOferta;
import com.tracker.service.EstadisticasService.ConteoEstado;
import com.tracker.service.EstadisticasService.ConteoEmpresa;
import com.tracker.service.EstadisticasService.ConteoMes;
import com.tracker.service.EstadisticasService.Resumen;
import com.tracker.service.Servicios;
import com.tracker.util.Alertas;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.util.StringConverter;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class EstadisticasController {

    private static final DateTimeFormatter FORMATO_MES = DateTimeFormatter.ofPattern("MMM yyyy", Locale.of("es", "ES"));

    @FXML
    private Label lblTotal;
    @FXML
    private Label lblAceptadas;
    @FXML
    private Label lblExito;
    @FXML
    private Label lblEmpresas;
    @FXML
    private Label lblSinDatos;
    @FXML
    private BarChart<String, Number> graficoEstados;
    @FXML
    private BarChart<String, Number> graficoEmpresas;
    @FXML
    private BarChart<String, Number> graficoMeses;
    @FXML
    private TableView<ConteoEstado> tablaEstados;
    @FXML
    private TableColumn<ConteoEstado, String> colEstado;
    @FXML
    private TableColumn<ConteoEstado, Long> colEstadoOfertas;
    @FXML
    private TableColumn<ConteoEstado, Double> colEstadoPorcentaje;

    private final ObjectProperty<Resumen> resumen = new SimpleObjectProperty<>();
    private final ObservableList<ConteoEstado> estados = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(capitalizar(c.getValue().estado().getValor())));
        colEstadoOfertas.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().ofertas()));
        colEstadoPorcentaje.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().porcentaje()));
        colEstadoPorcentaje.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : porcentaje(valor));
            }
        });
        tablaEstados.setItems(estados);
        for (BarChart<String, Number> grafico : List.of(graficoEstados, graficoEmpresas, graficoMeses)) {
            ((NumberAxis) grafico.getYAxis()).setTickLabelFormatter(new StringConverter<>() {
                @Override
                public String toString(Number valor) {
                    return valor.doubleValue() == Math.rint(valor.doubleValue()) ? String.valueOf(valor.intValue()) : "";
                }

                @Override
                public Number fromString(String texto) {
                    return Integer.valueOf(texto);
                }
            });
        }

        lblTotal.textProperty().bind(Bindings.createStringBinding(
                () -> resumen.get() == null ? "—" : String.valueOf(resumen.get().total()), resumen));
        lblAceptadas.textProperty().bind(Bindings.createStringBinding(
                () -> resumen.get() == null ? "—" : String.valueOf(resumen.get().aceptadas()), resumen));
        lblExito.textProperty().bind(Bindings.createStringBinding(
                () -> resumen.get() == null ? "—" : porcentaje(resumen.get().porcentajeExito()), resumen));
        lblEmpresas.textProperty().bind(Bindings.createStringBinding(
                () -> resumen.get() == null ? "—" : String.valueOf(resumen.get().porEmpresa().stream()
                        .filter(e -> e.ofertas() > 0).count()), resumen));
        var sinDatos = Bindings.createBooleanBinding(
                () -> resumen.get() == null || resumen.get().total() == 0, resumen);
        lblSinDatos.visibleProperty().bind(sinDatos);
        lblSinDatos.managedProperty().bind(sinDatos);

        lblTotal.sceneProperty().addListener((obs, anterior, escena) -> {
            if (escena != null) {
                escena.getAccelerators().put(new KeyCodeCombination(KeyCode.F5), this::actualizar);
            }
        });

        actualizar();
    }

    @FXML
    private void actualizar() {
        try {
            Resumen datos = Servicios.estadisticas().resumen();
            resumen.set(datos);
            estados.setAll(datos.porEstado());
            pintarEstados(datos.porEstado());
            pintarEmpresas(datos.porEmpresa());
            pintarMeses(datos.porMes());
        } catch (DatosException e) {
            Alertas.error("No se pudieron calcular las estadísticas", e.getMessage());
        }
    }

    private void pintarEstados(List<ConteoEstado> conteos) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (ConteoEstado conteo : conteos) {
            serie.getData().add(new XYChart.Data<>(capitalizar(conteo.estado().getValor()), conteo.ofertas()));
        }
        graficoEstados.getData().setAll(List.of(serie));
        for (int i = 0; i < conteos.size(); i++) {
            EstadoOferta estado = conteos.get(i).estado();
            XYChart.Data<String, Number> dato = serie.getData().get(i);
            dato.getNode().getStyleClass().add("barra-" + estado.getValor());
            describir(dato, conteos.get(i).ofertas() + " ofertas (" + porcentaje(conteos.get(i).porcentaje()) + ")");
        }
    }

    private void pintarEmpresas(List<ConteoEmpresa> conteos) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        conteos.stream().filter(c -> c.ofertas() > 0).limit(10)
                .forEach(c -> serie.getData().add(new XYChart.Data<>(c.empresa(), c.ofertas())));
        graficoEmpresas.getData().setAll(List.of(serie));
        serie.getData().forEach(dato -> describir(dato, dato.getYValue() + " ofertas"));
    }

    private void pintarMeses(List<ConteoMes> conteos) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (ConteoMes conteo : conteos) {
            serie.getData().add(new XYChart.Data<>(capitalizar(FORMATO_MES.format(conteo.mes())), conteo.ofertas()));
        }
        graficoMeses.getData().setAll(List.of(serie));
        serie.getData().forEach(dato -> describir(dato, dato.getYValue() + " postulaciones"));
    }

    private static void describir(XYChart.Data<String, Number> dato, String texto) {
        if (dato.getNode() != null) {
            Tooltip.install(dato.getNode(), new Tooltip(dato.getXValue() + ": " + texto));
        }
    }

    private static String porcentaje(double valor) {
        return String.format(Locale.of("es", "ES"), "%.1f %%", valor);
    }

    private static String capitalizar(String texto) {
        return texto.isEmpty() ? texto : Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}
