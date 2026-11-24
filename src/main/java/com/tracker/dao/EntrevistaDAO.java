package com.tracker.dao;

import com.tracker.model.Entrevista;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acceso JDBC a la tabla ENTREVISTA.
 */
public class EntrevistaDAO {

    private static final String SELECT_BASE =
            "SELECT id, id_oferta, fecha, tipo, notas, resultado FROM entrevista";

    /**
     * @param con      conexión abierta
     * @param idOferta oferta
     * @return entrevistas de la oferta ordenadas por fecha
     * @throws SQLException si falla la consulta
     */
    public List<Entrevista> listarPorOferta(Connection con, int idOferta) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE id_oferta = ? ORDER BY fecha, id")) {
            ps.setInt(1, idOferta);
            try (ResultSet rs = ps.executeQuery()) {
                List<Entrevista> entrevistas = new ArrayList<>();
                while (rs.next()) {
                    entrevistas.add(mapear(rs));
                }
                return entrevistas;
            }
        }
    }

    /**
     * @param con conexión abierta
     * @param id  identificador
     * @return la entrevista si existe
     * @throws SQLException si falla la consulta
     */
    public Optional<Entrevista> buscarPorId(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    /**
     * Inserta la entrevista y le asigna el id generado.
     *
     * @param con        conexión abierta
     * @param entrevista entrevista a insertar
     * @throws SQLException si falla la inserción
     */
    public void insertar(Connection con, Entrevista entrevista) throws SQLException {
        String sql = "INSERT INTO entrevista (id_oferta, fecha, tipo, notas, resultado) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, entrevista.getIdOferta());
            ps.setDate(2, Date.valueOf(entrevista.getFecha()));
            ps.setString(3, entrevista.getTipo());
            ps.setString(4, entrevista.getNotas());
            ps.setString(5, entrevista.getResultado());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entrevista.setId(keys.getInt(1));
                }
            }
        }
    }

    /**
     * @param con        conexión abierta
     * @param entrevista entrevista con los datos nuevos
     * @return {@code true} si se actualizó
     * @throws SQLException si falla la actualización
     */
    public boolean actualizar(Connection con, Entrevista entrevista) throws SQLException {
        String sql = "UPDATE entrevista SET fecha = ?, tipo = ?, notas = ?, resultado = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(entrevista.getFecha()));
            ps.setString(2, entrevista.getTipo());
            ps.setString(3, entrevista.getNotas());
            ps.setString(4, entrevista.getResultado());
            ps.setInt(5, entrevista.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * @param con conexión abierta
     * @param id  identificador
     * @return {@code true} si se borró
     * @throws SQLException si falla el borrado
     */
    public boolean borrar(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM entrevista WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * @param con      conexión abierta
     * @param idOferta oferta
     * @return número de entrevistas borradas
     * @throws SQLException si falla el borrado
     */
    public int borrarPorOferta(Connection con, int idOferta) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM entrevista WHERE id_oferta = ?")) {
            ps.setInt(1, idOferta);
            return ps.executeUpdate();
        }
    }

    /**
     * Borra las entrevistas de todas las ofertas de una empresa (subconsulta).
     *
     * @param con       conexión abierta
     * @param idEmpresa empresa
     * @return número de entrevistas borradas
     * @throws SQLException si falla el borrado
     */
    public int borrarPorEmpresa(Connection con, int idEmpresa) throws SQLException {
        String sql = "DELETE FROM entrevista WHERE id_oferta IN (SELECT id FROM oferta WHERE id_empresa = ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEmpresa);
            return ps.executeUpdate();
        }
    }

    private static Entrevista mapear(ResultSet rs) throws SQLException {
        Entrevista entrevista = new Entrevista();
        entrevista.setId(rs.getInt("id"));
        entrevista.setIdOferta(rs.getInt("id_oferta"));
        entrevista.setFecha(rs.getDate("fecha").toLocalDate());
        entrevista.setTipo(rs.getString("tipo"));
        entrevista.setNotas(rs.getString("notas"));
        entrevista.setResultado(rs.getString("resultado"));
        return entrevista;
    }
}
