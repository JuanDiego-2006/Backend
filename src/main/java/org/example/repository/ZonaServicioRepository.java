package org.example.repository;

import org.example.DBConfig.DBConfig;
import org.example.models.ZonaServicio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ZonaServicioRepository {

    public ZonaServicio findByMusicoAndCiudad(int musicoId, int ciudadId) throws SQLException {
        String query = "SELECT * FROM ZONA_SERVICIO WHERE musico_id = ? AND ciudad_id = ?";
        ZonaServicio zona = null;

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, musicoId);
            stmt.setInt(2, ciudadId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    zona = new ZonaServicio();
                    zona.setZonaServicioId(rs.getInt("zona_id"));
                    zona.setMusicoId(rs.getInt("musico_id"));
                    zona.setCiudadId(rs.getInt("ciudad_id"));
                    zona.setCostoTraslado(rs.getDouble("costo_traslado"));
                }
            }
        }
        return zona;
    }

    public void save(ZonaServicio zona) throws SQLException {
        String query = "INSERT INTO ZONA_SERVICIO (musico_id, ciudad_id, costo_traslado) VALUES (?, ?, ?)";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, zona.getMusicoId());
            stmt.setInt(2, zona.getCiudadId());
            stmt.setDouble(3, zona.getCostoTraslado());
            stmt.executeUpdate();
        }
    }
}