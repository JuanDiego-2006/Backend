package org.example.repository;

import org.example.DBConfig.DBConfig;
import org.example.models.Contratacion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ContratacionRepository {

    public void save(Contratacion c) throws SQLException {
        String query = "INSERT INTO CONTRATACION (cotizacion_id, fecha_evento_inicio, fecha_evento_fin, direccion_evento, monto_total, monto_adelanto_requerido, estado_id, fecha_limite_pago) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, c.getCotizacionId());
            stmt.setTimestamp(2, c.getFechaEventoInicio());
            stmt.setTimestamp(3, c.getFechaEventoFin());
            stmt.setString(4, c.getDireccionEvento());
            stmt.setDouble(5, c.getMontoTotal());
            stmt.setDouble(6, c.getMontoAdelantoRequerido());
            stmt.setInt(7, c.getEstadoId());
            stmt.setTimestamp(8, c.getFechaLimitePago());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) c.setContratacionId(rs.getInt(1));
            }
        }
    }

    public Contratacion findById(int id) throws SQLException {
        String query = "SELECT * FROM CONTRATACION WHERE contratacion_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Contratacion> findByUserId(int userId, int tipoUsuario) throws SQLException {
        List<Contratacion> list = new ArrayList<>();
        String column = (tipoUsuario == 1) ? "c.cliente_id" : "c.musico_id";

        String query = "SELECT ct.*, c.solicitud_id FROM CONTRATACION ct " +
                "JOIN COTIZACION c ON ct.cotizacion_id = c.cotizacion_id " +
                "WHERE " + column + " = ? ORDER BY ct.fecha_evento_inicio DESC";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Contratacion c = mapRow(rs);
                    c.setSolicitudId(rs.getInt("solicitud_id"));
                    list.add(c);
                }
            }
        }
        return list;
    }

    public void confirmPayment(int contratacionId, String referenciaPago, Timestamp fechaPago) throws SQLException {
        String query = "UPDATE CONTRATACION SET estado_id = ?, referencia_pago = ?, fecha_pago_adelanto = ? WHERE contratacion_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, 2); // Estado 2 = CONFIRMADO
            stmt.setString(2, referenciaPago);
            stmt.setTimestamp(3, fechaPago);
            stmt.setInt(4, contratacionId);
            stmt.executeUpdate();
        }
    }

    private Contratacion mapRow(ResultSet rs) throws SQLException {
        Contratacion c = new Contratacion();
        c.setContratacionId(rs.getInt("contratacion_id"));
        c.setCotizacionId(rs.getInt("cotizacion_id"));
        c.setFechaEventoInicio(rs.getTimestamp("fecha_evento_inicio"));
        c.setFechaEventoFin(rs.getTimestamp("fecha_evento_fin"));
        c.setDireccionEvento(rs.getString("direccion_evento"));
        c.setMontoTotal(rs.getDouble("monto_total"));
        c.setMontoAdelantoRequerido(rs.getDouble("monto_adelanto_requerido"));
        c.setReferenciaPago(rs.getString("referencia_pago"));
        c.setEstadoId(rs.getInt("estado_id"));
        c.setFechaAcuerdo(rs.getTimestamp("fecha_acuerdo"));
        c.setFechaLimitePago(rs.getTimestamp("fecha_limite_pago"));
        c.setFechaPagoAdelanto(rs.getTimestamp("fecha_pago_adelanto"));
        return c;
    }

    public int countByMusicianId(int musicoId) throws SQLException {
        String query = "SELECT COUNT(*) FROM CONTRATACION ct " +
                "JOIN COTIZACION c ON ct.cotizacion_id = c.cotizacion_id " +
                "WHERE c.musico_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, musicoId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public Contratacion findBySolicitudId(int solicitudId) throws SQLException {
        String query = "SELECT ct.* FROM CONTRATACION ct " +
                "JOIN COTIZACION c ON ct.cotizacion_id = c.cotizacion_id " +
                "WHERE c.solicitud_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, solicitudId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int[] getContractsByMonth(int musicoId) throws SQLException {
        int[] stats = new int[12];
        String query = "SELECT MONTH(ct.fecha_evento_inicio) as mes, COUNT(*) as total " +
                "FROM CONTRATACION ct " +
                "JOIN COTIZACION c ON ct.cotizacion_id = c.cotizacion_id " +
                "WHERE c.musico_id = ? " +
                "AND YEAR(ct.fecha_evento_inicio) = YEAR(CURDATE()) " +
                "GROUP BY MONTH(ct.fecha_evento_inicio)";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, musicoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int mes = rs.getInt("mes");
                    if (mes >= 1 && mes <= 12) stats[mes - 1] = rs.getInt("total");
                }
            }
        }
        return stats;
    }

    public java.util.Map<String, Object> getContratoDetalle(int contratacionId) throws SQLException {
        String query = "SELECT " +
                "ct.contratacion_id, ct.fecha_evento_inicio, ct.fecha_evento_fin, " +
                "ct.monto_total, ct.monto_adelanto_requerido, ct.fecha_acuerdo, " +
                "u.nombre_completo AS nombre_cliente, u.telefono AS telefono_cliente, " +
                "pm.nombre_artistico, pm.musico_id, " +
                "sc.detalles_peticion, " +  // Para extraer la dirección escrita por el cliente
                "ci.nombre AS nombre_ciudad, ci.estado_o_provincia " + // Para el nombre de la ciudad
                "FROM CONTRATACION ct " +
                "JOIN COTIZACION c ON ct.cotizacion_id = c.cotizacion_id " +
                "JOIN SOLICITUD_COTIZACION sc ON c.solicitud_id = sc.solicitud_id " +
                "LEFT JOIN CAT_CIUDADES ci ON sc.ciudad_evento_id = ci.ciudad_id " +
                "JOIN USUARIO u ON c.cliente_id = u.usuario_id " +
                "JOIN PERFIL_MUSICO pm ON c.musico_id = pm.musico_id " +
                "WHERE ct.contratacion_id = ?";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, contratacionId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    java.util.Map<String, Object> map = new java.util.HashMap<>();
                    map.put("contratacionId", rs.getInt("contratacion_id"));
                    map.put("fechaInicio", rs.getTimestamp("fecha_evento_inicio"));
                    map.put("fechaFin", rs.getTimestamp("fecha_evento_fin"));

                    String detalles = rs.getString("detalles_peticion");
                    String ciudad = rs.getString("nombre_ciudad");
                    String estado = rs.getString("estado_o_provincia");

                    String direccionEspecifica = "Dirección por definir";
                    if (detalles != null) {
                        Pattern p = Pattern.compile("Dirección Exacta:\\s*(.*)");
                        Matcher m = p.matcher(detalles);
                        if (m.find()) {
                            direccionEspecifica = m.group(1).trim();
                        }
                    }

                    String direccionCompleta = direccionEspecifica;
                    if (ciudad != null) {
                        direccionCompleta += ", " + ciudad;
                        if (estado != null) {
                            direccionCompleta += " (" + estado + ")";
                        }
                    }

                    map.put("direccion", direccionCompleta);

                    map.put("montoTotal", rs.getDouble("monto_total"));
                    map.put("anticipo", rs.getDouble("monto_adelanto_requerido"));
                    map.put("fechaFirma", rs.getTimestamp("fecha_acuerdo"));
                    map.put("nombreCliente", rs.getString("nombre_cliente"));
                    map.put("telefonoCliente", rs.getString("telefono_cliente"));
                    map.put("nombreMusico", rs.getString("nombre_artistico"));
                    return map;
                }
            }
        }
        return null;
    }
}