package com.tracker.db;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public final class ConfiguracionBD {

    private static final String ARCHIVO_CONFIG = "config.properties";

    private ConfiguracionBD() {
    }

    public static Map<String, Object> propiedadesJpa() {
        Properties props = cargarPropiedades();
        String url = valor("TRACKER_DB_URL", props.getProperty("db.url"));
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("No se ha configurado db.url en " + ARCHIVO_CONFIG);
        }
        Map<String, Object> jpa = new HashMap<>();
        jpa.put("jakarta.persistence.jdbc.url", url);
        jpa.put("jakarta.persistence.jdbc.user", valor("TRACKER_DB_USER", props.getProperty("db.user", "root")));
        jpa.put("jakarta.persistence.jdbc.password", valor("TRACKER_DB_PASSWORD", props.getProperty("db.password", "")));
        jpa.put("hibernate.hbm2ddl.auto", props.getProperty("db.ddl", "update"));
        jpa.put("hibernate.show_sql", props.getProperty("db.showSql", "false"));
        return jpa;
    }

    private static Properties cargarPropiedades() {
        Properties props = new Properties();
        try (InputStream in = ConfiguracionBD.class.getResourceAsStream("/" + ARCHIVO_CONFIG)) {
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
