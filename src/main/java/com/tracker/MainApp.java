package com.tracker;

import com.tracker.util.Navegador;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Punto de entrada de la aplicación JavaFX. Carga la ventana principal
 * ({@code main.fxml}) y aplica la hoja de estilos del Manual de estilo.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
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
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
