package com.tracker;

import com.tracker.db.ConfiguracionBD;
import com.tracker.db.DatosException;
import com.tracker.db.GestorJpa;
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
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainApp extends Application {

    private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

    @Override
    public void start(Stage stage) throws IOException {
        LOG_HIBERNATE.setLevel(Level.WARNING);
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

    @Override
    public void stop() {
        Servicios.cerrar();
    }

    private boolean conectarBaseDatos() {
        try {
            Servicios.inicializar(new GestorJpa(ConfiguracionBD.propiedadesJpa()));
            return true;
        } catch (DatosException | IllegalStateException e) {
            Alertas.error("No se pudo conectar con la base de datos",
                    e.getMessage() + "\n\nRevisa config.properties o las variables de entorno TRACKER_DB_*.");
            return false;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
