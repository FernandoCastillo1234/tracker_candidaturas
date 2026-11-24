package com.tracker.db;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Proveedor de conexiones a MySQL con la configuración externalizada.
 * <p>
 * El orden de prioridad es: variables de entorno ({@code TRACKER_DB_URL},
 * {@code TRACKER_DB_USER}, {@code TRACKER_DB_PASSWORD}) &gt; archivo
 * {@code config.properties} del directorio de trabajo &gt; {@code config.properties}
 * incluido en el classpath.
 */
public class ConexionBD implements ProveedorConexion {

    private static final String ARCHIVO_CONFIG = "config.properties";

    private final String url;
    private final String usuario;
    private final String password;
    private final boolean inicializarEsquema;

    /**
     * Carga la configuración desde las fuentes indicadas en la descripción de la clase.
     *
     * @throws IllegalStateException si no se puede leer la configuración
     */
    public ConexionBD() {
        Properties props = cargarPropiedades();
        this.url = valor("TRACKER_DB_URL", props.getProperty("db.url"));
        this.usuario = valor("TRACKER_DB_USER", props.getProperty("db.user"));
        this.password = valor("TRACKER_DB_PASSWORD", props.getProperty("db.password", ""));
        this.inicializarEsquema = Boolean.parseBoolean(props.getProperty("db.initSchema", "false"));
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("No se ha configurado db.url en " + ARCHIVO_CONFIG);
        }
    }

    @Override
    public Connection getConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, password);
    }

    /**
     * @return {@code true} si se debe ejecutar schema.sql al arrancar
     */
    public boolean isInicializarEsquema() {
        return inicializarEsquema;
    }

    /**
     * @return URL JDBC configurada (útil para mensajes de error)
     */
    public String getUrl() {
        return url;
    }

    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream in = ConexionBD.class.getResourceAsStream("/" + ARCHIVO_CONFIG)) {
            if (in != null) {
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
            Path externo = Path.of(ARCHIVO_CONFIG);
            if (Files.exists(externo)) {
                try (Reader reader = Files.newBufferedReader(externo, StandardCharsets.UTF_8)) {
                    props.load(reader);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO_CONFIG + ": " + e.getMessage(), e);
        }
        return props;
    }

    private static String valor(String variableEntorno, String porDefecto) {
        String env = System.getenv(variableEntorno);
        return env != null && !env.isBlank() ? env : porDefecto;
    }
}
