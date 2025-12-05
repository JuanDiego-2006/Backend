package org.example.repository;

import org.example.DBConfig.DBConfig;
import org.example.models.Resenia;
import org.example.models.dto.ReseniaDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReseniaRepository {

    public void save(Resenia resenia) throws SQLException {
        String query = "INSERT INTO RESEÑA (contratacion_id, calificacion, comentario) VALUES (?, ?, ?)";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, resenia.getContratacionId());
            stmt.setInt(2, resenia.getCalificacion());
            stmt.setString(3, resenia.getComentario());
            stmt.executeUpdate();
        }
    }


    public int findMusicoIdByContratacion(int contratacionId) throws SQLException {
        String query =
                "SELECT cot.musico_id " +
                        "FROM CONTRATACION c " +
                        "JOIN COTIZACION cot ON c.cotizacion_id = cot.cotizacion_id " +
                        "WHERE c.contratacion_id = ?";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, contratacionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("musico_id");
                }
            }
        }
        return -1;
    }

    public boolean existsByContratacion(int contratacionId) throws SQLException {
        String query = "SELECT COUNT(*) FROM RESEÑA WHERE contratacion_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, contratacionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }


    public List<ReseniaDTO> findByMusicoId(int musicoId) throws SQLException {
        List<ReseniaDTO> reviews = new ArrayList<>();
        String query =
                "SELECT r.reseña_id, r.calificacion, r.comentario, r.fecha_creacion, u.nombre_completo " +
                        "FROM RESEÑA r " +
                        "JOIN CONTRATACION c ON r.contratacion_id = c.contratacion_id " +
                        "JOIN COTIZACION cot ON c.cotizacion_id = cot.cotizacion_id " +
                        "JOIN USUARIO u ON cot.cliente_id = u.usuario_id " +
                        "WHERE cot.musico_id = ? " +
                        "ORDER BY r.fecha_creacion DESC";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, musicoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reviews.add(new ReseniaDTO(
                            rs.getInt("reseña_id"),
                            rs.getInt("calificacion"),
                            rs.getString("comentario"),
                            rs.getString("nombre_completo"),
                            rs.getTimestamp("fecha_creacion")
                    ));
                }
            }
        }
        return reviews;
    }

    public double getAverageRating(int musicoId) throws SQLException {
        String query =
                "SELECT AVG(r.calificacion) " +
                        "FROM RESEÑA r " +
                        "JOIN CONTRATACION c ON r.contratacion_id = c.contratacion_id " +
                        "JOIN COTIZACION cot ON c.cotizacion_id = cot.cotizacion_id " + // <-- JOIN NUEVO
                        "WHERE cot.musico_id = ?";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, musicoId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        }
        return 0.0;
    }

    public int getTotalReviews(int musicoId) throws SQLException {
        String query =
                "SELECT COUNT(*) " +
                        "FROM RESEÑA r " +
                        "JOIN CONTRATACION c ON r.contratacion_id = c.contratacion_id " +
                        "JOIN COTIZACION cot ON c.cotizacion_id = cot.cotizacion_id " + // <-- JOIN NUEVO
                        "WHERE cot.musico_id = ?"; // <-- Usamos cot.musico_id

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

    public Resenia findById(int reseniaId) throws SQLException {
        String query = "SELECT * FROM RESEÑA WHERE reseña_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, reseniaId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Resenia r = new Resenia();
                    r.setReseniaId(rs.getInt("reseña_id"));
                    r.setContratacionId(rs.getInt("contratacion_id"));
                    r.setCalificacion(rs.getInt("calificacion"));
                    r.setComentario(rs.getString("comentario"));
                    r.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
                    return r;
                }
            }
        }
        return null;
    }

    public void update(Resenia resenia) throws SQLException {
        String query = "UPDATE RESEÑA SET calificacion = ?, comentario = ? WHERE reseña_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, resenia.getCalificacion());
            stmt.setString(2, resenia.getComentario());
            stmt.setInt(3, resenia.getReseniaId());
            stmt.executeUpdate();
        }
    }
}