package org.example.repository;

import org.example.DBConfig.DBConfig;
import org.example.models.Recurso;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RecursoRepository {
    public void save(Recurso recurso) throws SQLException {
        String query = "INSERT INTO RECURSOS (musico_id, tipo_recurso_id, url, orden) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, recurso.getMusicoId());
            stmt.setInt(2, recurso.getTipoRecursoId());
            stmt.setString(3, recurso.getUrl());
            stmt.setInt(4, recurso.getOrden());
            stmt.executeUpdate();
        }
    }

    public Recurso findById(int recursoId) throws SQLException {
        String query = "SELECT * FROM RECURSOS WHERE recurso_id = ?";
        Recurso recurso = null;
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, recursoId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    recurso = new Recurso();
                    recurso.setRecursoId(rs.getInt("recurso_id"));
                    recurso.setMusicoId(rs.getInt("musico_id"));
                    recurso.setTipoRecursoId(rs.getInt("tipo_recurso_id"));
                    recurso.setUrl(rs.getString("url"));
                    recurso.setOrden(rs.getInt("orden"));
                }
            }
        }
        return recurso;
    }

    public void delete(int recursoId) throws SQLException {
        String query = "DELETE FROM RECURSOS WHERE recurso_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, recursoId);
            stmt.executeUpdate();
        }
    }
}