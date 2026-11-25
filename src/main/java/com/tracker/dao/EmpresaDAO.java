package com.tracker.dao;

import com.tracker.model.Empresa;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmpresaDAO {

    private static final String SELECT_BASE = """
            SELECT e.id, e.nombre, e.sector, e.web, e.fechaRegistro,
                   (SELECT COUNT(*) FROM oferta o WHERE o.id_empresa = e.id) AS num_ofertas
            FROM empresa e
            """;

    public List<Empresa> listar(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_BASE + " ORDER BY e.nombre");
             ResultSet rs = ps.executeQuery()) {
            List<Empresa> empresas = new ArrayList<>();
            while (rs.next()) {
                empresas.add(mapear(rs));
            }
            return empresas;
        }
    }

    public List<Empresa> buscar(Connection con, String texto) throws SQLException {
        String sql = SELECT_BASE + " WHERE LOWER(e.nombre) LIKE ? OR LOWER(e.sector) LIKE ? ORDER BY e.nombre";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            String patron = "%" + texto.toLowerCase() + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                List<Empresa> empresas = new ArrayList<>();
                while (rs.next()) {
                    empresas.add(mapear(rs));
                }
                return empresas;
            }
        }
    }

    public Optional<Empresa> buscarPorId(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE e.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Empresa> buscarPorNombre(Connection con, String nombre) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE LOWER(e.nombre) = ?")) {
            ps.setString(1, nombre.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    public void insertar(Connection con, Empresa empresa) throws SQLException {
        String sql = "INSERT INTO empresa (nombre, sector, web, fechaRegistro) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            rellenar(ps, empresa);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    empresa.setId(keys.getInt(1));
                }
            }
        }
    }

    public boolean actualizar(Connection con, Empresa empresa) throws SQLException {
        String sql = "UPDATE empresa SET nombre = ?, sector = ?, web = ?, fechaRegistro = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            rellenar(ps, empresa);
            ps.setInt(5, empresa.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean borrar(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM empresa WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static void rellenar(PreparedStatement ps, Empresa empresa) throws SQLException {
        ps.setString(1, empresa.getNombre().trim());
        ps.setString(2, empresa.getSector());
        ps.setString(3, empresa.getWeb());
        ps.setDate(4, Date.valueOf(empresa.getFechaRegistro()));
    }

    private static Empresa mapear(ResultSet rs) throws SQLException {
        Empresa empresa = new Empresa(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("sector"),
                rs.getString("web"),
                rs.getDate("fechaRegistro").toLocalDate());
        empresa.setNumOfertas(rs.getInt("num_ofertas"));
        return empresa;
    }
}
