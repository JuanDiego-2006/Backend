package org.example.repository;

import org.example.DBConfig.DBConfig;
import org.example.models.BloqueoAgenda;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BloqueoAgendaRepository {

    public void save(BloqueoAgenda bloqueo) throws SQLException {
        String query = "INSERT INTO BLOQUEO_AGENDA (musico_id, fecha_inicio, fecha_fin, motivo) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, bloqueo.getMusicoId());
            stmt.setTimestamp(2, bloqueo.getFechaInicio());
            stmt.setTimestamp(3, bloqueo.getFechaFin());
            stmt.setString(4, bloqueo.getMotivo());
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    bloqueo.setBloqueoId(generatedKeys.getInt(1));
                }
            }
        }
    }

    public void delete(int bloqueoId) throws SQLException {
        String query = "DELETE FROM BLOQUEO_AGENDA WHERE bloqueo_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, bloqueoId);
            stmt.executeUpdate();
        }
    }

    public List<BloqueoAgenda> findByMusicoId(int musicoId) throws SQLException {
        List<BloqueoAgenda> bloqueos = new ArrayList<>();
        String query = "SELECT * FROM BLOQUEO_AGENDA WHERE musico_id = ? ORDER BY fecha_inicio ASC";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, musicoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BloqueoAgenda b = new BloqueoAgenda();
                    b.setBloqueoId(rs.getInt("bloqueo_id"));
                    b.setMusicoId(rs.getInt("musico_id"));
                    b.setFechaInicio(rs.getTimestamp("fecha_inicio"));
                    b.setFechaFin(rs.getTimestamp("fecha_fin"));
                    b.setMotivo(rs.getString("motivo"));
                    bloqueos.add(b);
                }
            }
        }
        return bloqueos;
    }

    public BloqueoAgenda findById(int bloqueoId) throws SQLException {
        String query = "SELECT * FROM BLOQUEO_AGENDA WHERE bloqueo_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, bloqueoId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BloqueoAgenda b = new BloqueoAgenda();
                    b.setBloqueoId(rs.getInt("bloqueo_id"));
                    b.setMusicoId(rs.getInt("musico_id"));
                    b.setFechaInicio(rs.getTimestamp("fecha_inicio"));
                    b.setFechaFin(rs.getTimestamp("fecha_fin"));
                    b.setMotivo(rs.getString("motivo"));
                    return b;
                }
            }
        }
        return null;
    }
}