package org.example.repository;

import org.example.DBConfig.DBConfig;
import org.example.models.SolicitudCotizacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SolicitudCotizacionRepository {
    public SolicitudCotizacion save(SolicitudCotizacion solicitud) throws SQLException {
        String query = "INSERT INTO SOLICITUD_COTIZACION (cliente_id, musico_id, fecha_evento_deseada, duracion_estimada_horas, ciudad_evento_id, detalles_peticion, estado_id) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, solicitud.getClienteId());
            stmt.setInt(2, solicitud.getMusicoId());
            stmt.setTimestamp(3, solicitud.getFechaEventoDeseada());
            stmt.setDouble(4, solicitud.getDuracionEstimadaHoras());
            stmt.setInt(5, solicitud.getCiudadEventoId());
            stmt.setString(6, solicitud.getDetallesPeticion());
            stmt.setInt(7, solicitud.getEstadoId());

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    solicitud.setSolicitudId(generatedKeys.getInt(1));
                }
            }
        }
        return solicitud;
    }

    public SolicitudCotizacion findById(int solicitudId) throws SQLException {
        String query = "SELECT * FROM SOLICITUD_COTIZACION WHERE solicitud_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, solicitudId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSolicitud(rs);
                }
            }
        }
        return null;
    }

    public List<SolicitudCotizacion> findByMusicoId(int musicoId) throws SQLException {
        List<SolicitudCotizacion> solicitudes = new ArrayList<>();
        String query = "SELECT * FROM SOLICITUD_COTIZACION WHERE musico_id = ? ORDER BY fecha_creacion DESC";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, musicoId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    solicitudes.add(mapResultSetToSolicitud(rs));
                }
            }
        }
        return solicitudes;
    }

    public List<SolicitudCotizacion> findByClienteId(int clienteId) throws SQLException {
        List<SolicitudCotizacion> solicitudes = new ArrayList<>();
        String query = "SELECT * FROM SOLICITUD_COTIZACION WHERE cliente_id = ? ORDER BY fecha_creacion DESC";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, clienteId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    solicitudes.add(mapResultSetToSolicitud(rs));
                }
            }
        }
        return solicitudes;
    }

    public void updateStatus(int solicitudId, int nuevoEstadoId) throws SQLException {
        String query = "UPDATE SOLICITUD_COTIZACION SET estado_id = ? WHERE solicitud_id = ?";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, nuevoEstadoId);
            stmt.setInt(2, solicitudId);
            stmt.executeUpdate();
        }
    }

    private SolicitudCotizacion mapResultSetToSolicitud(ResultSet rs) throws SQLException {
        SolicitudCotizacion s = new SolicitudCotizacion();
        s.setSolicitudId(rs.getInt("solicitud_id"));
        s.setClienteId(rs.getInt("cliente_id"));
        s.setMusicoId(rs.getInt("musico_id"));
        s.setFechaEventoDeseada(rs.getTimestamp("fecha_evento_deseada"));
        s.setDuracionEstimadaHoras(rs.getDouble("duracion_estimada_horas"));
        s.setCiudadEventoId(rs.getInt("ciudad_evento_id"));
        s.setDetallesPeticion(rs.getString("detalles_peticion"));
        s.setEstadoId(rs.getInt("estado_id"));
        s.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
        return s;
    }

    public int countByMusicoId(int musicoId) throws SQLException {
        String query = "SELECT COUNT(*) FROM SOLICITUD_COTIZACION WHERE musico_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, musicoId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public int[] getRequestsByMonth(int musicoId) throws SQLException {
        int[] stats = new int[12];
        String query = "SELECT MONTH(fecha_creacion) as mes, COUNT(*) as total " +
                "FROM SOLICITUD_COTIZACION " +
                "WHERE musico_id = ? AND YEAR(fecha_creacion) = YEAR(CURDATE()) " +
                "GROUP BY MONTH(fecha_creacion)";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, musicoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int mes = rs.getInt("mes");
                    if (mes >= 1 && mes <= 12) {
                        stats[mes - 1] = rs.getInt("total");
                    }
                }
            }
        }
        return stats;
    }
}