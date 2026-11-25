package com.tracker.db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class InicializadorEsquema {

    private static final String SCRIPT = "/schema.sql";

    private InicializadorEsquema() {
    }

    public static void ejecutar(ProveedorConexion proveedor) throws SQLException {
        List<String> sentencias = leerSentencias();
        try (Connection con = proveedor.getConexion(); Statement st = con.createStatement()) {
            for (String sql : sentencias) {
                st.execute(sql);
            }
        }
    }

    static List<String> leerSentencias() {
        String contenido;
        try (InputStream in = InicializadorEsquema.class.getResourceAsStream(SCRIPT)) {
            if (in == null) {
                throw new IllegalStateException("No se encuentra " + SCRIPT + " en el classpath");
            }
            contenido = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + SCRIPT, e);
        }

        StringBuilder sinComentarios = new StringBuilder();
        for (String linea : contenido.split("\\R")) {
            if (!linea.trim().startsWith("--")) {
                sinComentarios.append(linea).append('\n');
            }
        }

        List<String> sentencias = new ArrayList<>();
        for (String sentencia : sinComentarios.toString().split(";")) {
            String limpia = sentencia.trim();
            String mayus = limpia.toUpperCase();
            if (!limpia.isEmpty() && !mayus.startsWith("CREATE DATABASE") && !mayus.startsWith("USE ")) {
                sentencias.add(limpia);
            }
        }
        return sentencias;
    }
}
