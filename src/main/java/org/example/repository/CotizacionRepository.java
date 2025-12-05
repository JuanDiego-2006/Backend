package org.example.repository;

import org.example.DBConfig.DBConfig;
import org.example.models.Cotizacion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CotizacionRepository {

    public void save(Cotizacion c) throws SQLException {
        String query = "INSERT INTO COTIZACION (solicitud_id, musico_id, cliente_id, paquete_id, precio_paquete_snapshot, costo_traslado, costo_manual_adicional, monto_total, detalles_cotizacion, estado_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, c.getSolicitudId());
            stmt.setInt(2, c.getMusicoId());
            stmt.setInt(3, c.getClienteId());
            if(c.getPaqueteId() != null) stmt.setInt(4, c.getPaqueteId()); else stmt.setNull(4, Types.INTEGER);
            stmt.setDouble(5, c.getPrecioPaqueteSnapshot());
            stmt.setDouble(6, c.getCostoTraslado());
            stmt.setDouble(7, c.getCostoManualAdicional());
            stmt.setDouble(8, c.getMontoTotal());
            stmt.setString(9, c.getDetallesCotizacion());
            stmt.setInt(10, c.getEstadoId());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) c.setCotizacionId(rs.getInt(1));
            }
        }
    }

    public Cotizacion findById(int id) throws SQLException {
        String query = "SELECT * FROM COTIZACION WHERE cotizacion_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Cotizacion> findByMusicoId(int musicoId) throws SQLException {
        String query = "SELECT * FROM COTIZACION WHERE musico_id = ? ORDER BY fecha_creacion DESC";
        return executeQuery(query, musicoId);
    }

    public List<Cotizacion> findByClienteId(int clienteId) throws SQLException {
        String query = "SELECT * FROM COTIZACION WHERE cliente_id = ? ORDER BY fecha_creacion DESC";
        return executeQuery(query, clienteId);
    }

    public void updateStatus(int cotizacionId, int nuevoEstadoId) throws SQLException {
        String query = "UPDATE COTIZACION SET estado_id = ? WHERE cotizacion_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, nuevoEstadoId);
            stmt.setInt(2, cotizacionId);
            stmt.executeUpdate();
        }
    }

    private List<Cotizacion> executeQuery(String query, int paramId) throws SQLException {
        List<Cotizacion> list = new ArrayList<>();
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, paramId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Cotizacion findBySolicitudId(int solicitudId) throws SQLException {
        String query = "SELECT * FROM COTIZACION WHERE solicitud_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, solicitudId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private Cotizacion mapRow(ResultSet rs) throws SQLException {
        Cotizacion c = new Cotizacion();
        c.setCotizacionId(rs.getInt("cotizacion_id"));
        c.setSolicitudId(rs.getInt("solicitud_id"));
        c.setMusicoId(rs.getInt("musico_id"));
        c.setClienteId(rs.getInt("cliente_id"));
        int pkgId = rs.getInt("paquete_id");
        if (!rs.wasNull()) c.setPaqueteId(pkgId);
        c.setPrecioPaqueteSnapshot(rs.getDouble("precio_paquete_snapshot"));
        c.setCostoTraslado(rs.getDouble("costo_traslado"));
        c.setCostoManualAdicional(rs.getDouble("costo_manual_adicional"));
        c.setMontoTotal(rs.getDouble("monto_total"));
        c.setDetallesCotizacion(rs.getString("detalles_cotizacion"));
        c.setEstadoId(rs.getInt("estado_id"));
        c.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
        return c;
    }
}
