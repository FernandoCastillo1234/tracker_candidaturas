package com.tracker;

/**
 * Lanzador auxiliar para ejecutar la aplicación desde el IDE sin configurar el
 * module-path de JavaFX (una clase que no extiende {@code Application}).
 */
public final class Launcher {

    private Launcher() {
    }

    /**
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {
        MainApp.main(args);
    }
}
