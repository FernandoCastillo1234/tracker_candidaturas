package com.tracker.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.function.Consumer;

/**
 * Centraliza la navegación entre pantallas: carga los FXML con {@link FXMLLoader}
 * y los muestra en la zona central de la ventana principal o en un diálogo modal.
 */
public final class Navegador {

    private static final String CARPETA_VISTAS = "/com/tracker/view/";
    private static final String HOJA_ESTILOS = CARPETA_VISTAS + "styles.css";

    private static StackPane contenedor;

    private Navegador() {
    }

    /**
     * Registra el panel donde se cargarán las pantallas.
     *
     * @param panel zona central de la ventana principal
     */
    public static void setContenedor(StackPane panel) {
        contenedor = panel;
    }

    /**
     * Muestra una pantalla en la zona central.
     *
     * @param fxml nombre del archivo FXML (por ejemplo {@code ofertas.fxml})
     * @param <T>  tipo del controlador
     * @return el controlador de la pantalla o {@code null} si no se pudo cargar
     */
    public static <T> T mostrar(String fxml) {
        return mostrar(fxml, controlador -> { });
    }

    /**
     * Muestra una pantalla en la zona central permitiendo preparar su controlador
     * (por ejemplo, pasarle la oferta a mostrar) antes de hacerla visible.
     *
     * @param fxml     nombre del archivo FXML
     * @param preparar acción que recibe el controlador recién creado
     * @param <T>      tipo del controlador
     * @return el controlador de la pantalla o {@code null} si no se pudo cargar
     */
    public static <T> T mostrar(String fxml, Consumer<T> preparar) {
        try {
            FXMLLoader loader = cargador(fxml);
            Parent vista = loader.load();
            T controlador = loader.getController();
            preparar.accept(controlador);
            contenedor.getChildren().setAll(vista);
            return controlador;
        } catch (IOException e) {
            Alertas.error("No se pudo abrir la pantalla", e.getMessage());
            return null;
        }
    }

    /**
     * Abre un FXML en una ventana modal y espera a que se cierre.
     *
     * @param fxml     nombre del archivo FXML
     * @param titulo   título de la ventana
     * @param preparar acción que recibe el controlador antes de mostrar el diálogo
     * @param <T>      tipo del controlador
     * @return el controlador del diálogo (ya cerrado) o {@code null} si no se pudo cargar
     */
    public static <T> T abrirDialogo(String fxml, String titulo, Consumer<T> preparar) {
        try {
            FXMLLoader loader = cargador(fxml);
            Parent vista = loader.load();
            T controlador = loader.getController();

            Stage dialogo = new Stage();
            dialogo.initModality(Modality.WINDOW_MODAL);
            if (contenedor != null && contenedor.getScene() != null) {
                dialogo.initOwner(contenedor.getScene().getWindow());
            }
            Scene scene = new Scene(vista);
            scene.getStylesheets().add(hojaEstilos());
            dialogo.setTitle(titulo);
            dialogo.setScene(scene);
            dialogo.setResizable(false);

            preparar.accept(controlador);
            dialogo.showAndWait();
            return controlador;
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario", e.getMessage());
            return null;
        }
    }

    /**
     * @return URL externa de la hoja de estilos común
     */
    public static String hojaEstilos() {
        return Navegador.class.getResource(HOJA_ESTILOS).toExternalForm();
    }

    private static FXMLLoader cargador(String fxml) throws IOException {
        URL url = Navegador.class.getResource(CARPETA_VISTAS + fxml);
        if (url == null) {
            throw new IOException("No existe la vista " + fxml);
        }
        return new FXMLLoader(url);
    }
}
