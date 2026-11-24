package com.tracker;

import com.tracker.db.ConexionBD;
import com.tracker.db.InicializadorEsquema;
import com.tracker.service.Servicios;
import com.tracker.util.Alertas;
import com.tracker.util.Navegador;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Punto de entrada de la aplicación JavaFX. Carga la ventana principal
 * ({@code main.fxml}) y aplica la hoja de estilos del Manual de estilo.
 * Antes de mostrarla comprueba la conexión con la base de datos.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        if (!conectarBaseDatos()) {
            Platform.exit();
            return;
        }

        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/com/tracker/view/main.fxml"));
        Parent raiz = loader.load();

        Scene scene = new Scene(raiz, 1200, 760);
        scene.getStylesheets().add(Navegador.hojaEstilos());

        stage.setTitle("Tracker de Candidaturas");
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Lee la configuración, crea las tablas si hace falta e inicializa los servicios.
     *
     * @return {@code true} si la base de datos está disponible
     */
    private boolean conectarBaseDatos() {
        try {
            ConexionBD conexion = new ConexionBD();
            if (conexion.isInicializarEsquema()) {
                InicializadorEsquema.ejecutar(conexion);
            }
            Servicios.inicializar(conexion);
            return true;
        } catch (SQLException | IllegalStateException e) {
            Alertas.error("No se pudo conectar con la base de datos",
                    e.getMessage() + "\n\nRevisa config.properties o las variables de entorno TRACKER_DB_*.");
            return false;
        }
    }

    /**
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
