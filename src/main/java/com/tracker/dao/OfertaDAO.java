package com.tracker.dao;

import com.tracker.model.Empresa;
import com.tracker.model.EstadoOferta;
import com.tracker.model.FiltroOferta;
import com.tracker.model.Oferta;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Acceso JDBC a la tabla OFERTA. Las consultas hacen JOIN con EMPRESA para
 * devolver cada oferta con su empresa asociada.
 */
public class OfertaDAO {

    private static final String SELECT_BASE = """
            SELECT o.id, o.titulo, o.descripcion, o.estado, o.fechaPostulacion, o.enlace,
                   o.salario, o.notas,
                   e.id AS e_id, e.nombre AS e_nombre, e.sector AS e_sector, e.web AS e_web,
                   e.fechaRegistro AS e_fechaRegistro,
                   (SELECT COUNT(*) FROM entrevista en WHERE en.id_oferta = o.id) AS num_entrevistas
            FROM oferta o
            INNER JOIN empresa e ON e.id = o.id_empresa
            """;

    /**
     * Busca ofertas aplicando dinámicamente los criterios no nulos del filtro.
     *
     * @param con    conexión abierta
     * @param filtro criterios de búsqueda (puede estar vacío para listar todas)
     * @return ofertas coincidentes, de la más reciente a la más antigua
     * @throws SQLException si falla la consulta
     */
    public List<Oferta> buscar(Connection con, FiltroOferta filtro) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();

        if (filtro.getTexto() != null && !filtro.getTexto().isBlank()) {
            sql.append(" AND LOWER(o.titulo) LIKE ?");
            parametros.add("%" + filtro.getTexto().trim().toLowerCase() + "%");
        }
        if (filtro.getIdEmpresa() != null) {
            sql.append(" AND o.id_empresa = ?");
            parametros.add(filtro.getIdEmpresa());
        }
        if (filtro.getEstado() != null) {
            sql.append(" AND o.estado = ?");
            parametros.add(filtro.getEstado().getValor());
        }
        if (filtro.getSalarioMin() != null) {
            sql.append(" AND o.salario >= ?");
            parametros.add(BigDecimal.valueOf(filtro.getSalarioMin()));
        }
        if (filtro.getSalarioMax() != null) {
            sql.append(" AND o.salario <= ?");
            parametros.add(BigDecimal.valueOf(filtro.getSalarioMax()));
        }
        if (filtro.getFechaDesde() != null) {
            sql.append(" AND o.fechaPostulacion >= ?");
            parametros.add(Date.valueOf(filtro.getFechaDesde()));
        }
        if (filtro.getFechaHasta() != null) {
            sql.append(" AND o.fechaPostulacion <= ?");
            parametros.add(Date.valueOf(filtro.getFechaHasta()));
        }
        sql.append(" ORDER BY o.fechaPostulacion DESC, o.id DESC");

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Oferta> ofertas = new ArrayList<>();
                while (rs.next()) {
                    ofertas.add(mapear(rs));
                }
                return ofertas;
            }
        }
    }

    /**
     * @param con conexión abierta
     * @param id  identificador
     * @return la oferta con su empresa, si existe
     * @throws SQLException si falla la consulta
     */
    public Optional<Oferta> buscarPorId(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_BASE + " WHERE o.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        }
    }

    /**
     * Comprueba si ya existe una oferta igual (mismo título, empresa y fecha).
     * Se usa para no duplicar registros al importar el CSV varias veces.
     *
     * @param con       conexión abierta
     * @param titulo    título de la oferta
     * @param idEmpresa empresa
     * @param fecha     fecha de postulación
     * @return {@code true} si ya existe
     * @throws SQLException si falla la consulta
     */
    public boolean existe(Connection con, String titulo, int idEmpresa, LocalDate fecha) throws SQLException {
        String sql = "SELECT 1 FROM oferta WHERE titulo = ? AND id_empresa = ? AND fechaPostulacion = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setInt(2, idEmpresa);
            ps.setDate(3, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Inserta la oferta y le asigna el id generado.
     *
     * @param con    conexión abierta
     * @param oferta oferta a insertar (debe tener empresa con id)
     * @throws SQLException si falla la inserción
     */
    public void insertar(Connection con, Oferta oferta) throws SQLException {
        String sql = """
                INSERT INTO oferta (id_empresa, titulo, descripcion, estado, fechaPostulacion, enlace, salario, notas)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            rellenar(ps, oferta);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    oferta.setId(keys.getInt(1));
                }
            }
        }
    }

    /**
     * @param con    conexión abierta
     * @param oferta oferta con los datos nuevos
     * @return {@code true} si se actualizó
     * @throws SQLException si falla la actualización
     */
    public boolean actualizar(Connection con, Oferta oferta) throws SQLException {
        String sql = """
                UPDATE oferta SET id_empresa = ?, titulo = ?, descripcion = ?, estado = ?,
                       fechaPostulacion = ?, enlace = ?, salario = ?, notas = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            rellenar(ps, oferta);
            ps.setInt(9, oferta.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cambia solo el estado de una candidatura.
     *
     * @param con    conexión abierta
     * @param id     identificador de la oferta
     * @param estado nuevo estado
     * @return {@code true} si se actualizó
     * @throws SQLException si falla la actualización
     */
    public boolean actualizarEstado(Connection con, int id, EstadoOferta estado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE oferta SET estado = ? WHERE id = ?")) {
            ps.setString(1, estado.getValor());
            ps.setInt(2, id);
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
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM oferta WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Borra todas las ofertas de una empresa.
     *
     * @param con       conexión abierta
     * @param idEmpresa empresa
     * @return número de ofertas borradas
     * @throws SQLException si falla el borrado
     */
    public int borrarPorEmpresa(Connection con, int idEmpresa) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM oferta WHERE id_empresa = ?")) {
            ps.setInt(1, idEmpresa);
            return ps.executeUpdate();
        }
    }

    private static void rellenar(PreparedStatement ps, Oferta oferta) throws SQLException {
        ps.setInt(1, oferta.getEmpresa().getId());
        ps.setString(2, oferta.getTitulo().trim());
        ps.setString(3, oferta.getDescripcion());
        ps.setString(4, oferta.getEstado().getValor());
        ps.setDate(5, Date.valueOf(oferta.getFechaPostulacion()));
        ps.setString(6, oferta.getEnlace());
        if (oferta.getSalario() == null) {
            ps.setNull(7, Types.DECIMAL);
        } else {
            ps.setBigDecimal(7, BigDecimal.valueOf(oferta.getSalario()));
        }
        ps.setString(8, oferta.getNotas());
    }

    private static Oferta mapear(ResultSet rs) throws SQLException {
        Empresa empresa = new Empresa(
                rs.getInt("e_id"),
                rs.getString("e_nombre"),
                rs.getString("e_sector"),
                rs.getString("e_web"),
                rs.getDate("e_fechaRegistro").toLocalDate());

        Oferta oferta = new Oferta();
        oferta.setId(rs.getInt("id"));
        oferta.setEmpresa(empresa);
        oferta.setTitulo(rs.getString("titulo"));
        oferta.setDescripcion(rs.getString("descripcion"));
        oferta.setEstado(EstadoOferta.desdeTexto(rs.getString("estado")));
        oferta.setFechaPostulacion(rs.getDate("fechaPostulacion").toLocalDate());
        oferta.setEnlace(rs.getString("enlace"));
        BigDecimal salario = rs.getBigDecimal("salario");
        oferta.setSalario(salario == null ? null : salario.doubleValue());
        oferta.setNotas(rs.getString("notas"));
        oferta.setNumEntrevistas(rs.getInt("num_entrevistas"));
        return oferta;
    }
}
