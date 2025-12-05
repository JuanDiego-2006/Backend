package org.example.repository;

import org.example.DBConfig.DBConfig;
import org.example.models.PerfilMusico; // Importar el modelo correcto

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PerfilMusicoRepository {
    public List<PerfilMusico> findAll() throws SQLException {
        List<PerfilMusico> perfiles = new ArrayList<>();
        String query = "SELECT * FROM PERFIL_MUSICO WHERE perfil_visible = true";
        try (
                Connection conn = DBConfig.getDataSource().getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                perfiles.add(mapResultSetToPerfilMusico(rs));
            }
        }
        return perfiles;
    }

    public List<PerfilMusico> search(String nombre, Integer ciudadId, Integer generoId, Double minCalificacion, Timestamp fechaEvento) throws SQLException {
        List<PerfilMusico> resultados = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT p.* FROM PERFIL_MUSICO p " +
                        "LEFT JOIN MUSICO_GENERO mg ON p.musico_id = mg.musico_id " +
                        "WHERE p.perfil_visible = true "
        );

        List<Object> params = new ArrayList<>();

        if (nombre != null && !nombre.trim().isEmpty()) {
            sql.append("AND p.nombre_artistico LIKE ? ");
            params.add("%" + nombre + "%");
        }

        if (ciudadId != null && ciudadId > 0) {
            sql.append("AND p.ubicacion_principal_id = ? ");
            params.add(ciudadId);
        }

        if (generoId != null && generoId > 0) {
            sql.append("AND mg.genero_id = ? ");
            params.add(generoId);
        }

        if (minCalificacion != null && minCalificacion > 0) {
            sql.append("AND p.calificacion_promedio >= ? ");
            params.add(minCalificacion);
        }

        if (fechaEvento != null) {
            sql.append("AND NOT EXISTS ( " +
                    "  SELECT 1 FROM BLOQUEO_AGENDA b " +
                    "  WHERE b.musico_id = p.musico_id " +
                    "  AND ? BETWEEN b.fecha_inicio AND b.fecha_fin " +
                    ") ");
            params.add(fechaEvento);
        }

        sql.append("ORDER BY p.calificacion_promedio DESC");

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapResultSetToPerfilMusico(rs));
                }
            }
        }
        return resultados;
    }

    public PerfilMusico findById(int id) throws SQLException {
        PerfilMusico perfil = null;
        String query = "SELECT * FROM PERFIL_MUSICO WHERE musico_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    perfil = mapResultSetToPerfilMusico(rs);
                }
            }
        }
        return perfil;
    }

    public void save(PerfilMusico perfil) throws SQLException {
        String query = "INSERT INTO PERFIL_MUSICO (musico_id, nombre_artistico, descripcion, ubicacion_principal_id, foto_perfil_url, perfil_visible) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, perfil.getMusicoId());
            stmt.setString(2, perfil.getNombreArtistico());
            stmt.setString(3, perfil.getDescripcion());
            stmt.setInt(4, perfil.getUbicacionPrincipalId());
            stmt.setString(5, perfil.getFotoPerfilUrl());
            stmt.setBoolean(6, perfil.isPerfilVisible());
            stmt.executeUpdate();
        }
    }

    public void update(PerfilMusico perfil) throws SQLException {
        String query = "UPDATE PERFIL_MUSICO SET nombre_artistico = ?, descripcion = ?, ubicacion_principal_id = ?, foto_perfil_url = ?, perfil_visible = ? WHERE musico_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, perfil.getNombreArtistico());
            stmt.setString(2, perfil.getDescripcion());
            stmt.setInt(3, perfil.getUbicacionPrincipalId());
            stmt.setString(4, perfil.getFotoPerfilUrl());
            stmt.setBoolean(5, perfil.isPerfilVisible());
            stmt.setInt(6, perfil.getMusicoId());
            stmt.executeUpdate();
        }
    }

    private PerfilMusico mapResultSetToPerfilMusico(ResultSet rs) throws SQLException {
        PerfilMusico p = new PerfilMusico();
        p.setMusicoId(rs.getInt("musico_id"));
        p.setNombreArtistico(rs.getString("nombre_artistico"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setUbicacionPrincipalId(rs.getInt("ubicacion_principal_id"));
        p.setFotoPerfilUrl(rs.getString("foto_perfil_url"));

        try {
            p.setCalificacionPromedio(rs.getDouble("calificacion_promedio"));
            p.setTotalResenas(rs.getInt("total_resenas"));
        } catch (SQLException e) {
            p.setCalificacionPromedio(0.0);
            p.setTotalResenas(0);
        }

        p.setPerfilVisible(rs.getBoolean("perfil_visible"));
        p.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
        return p;
    }

    public void updateRating(int musicoId, double newAverage, int newTotal) throws SQLException {
        String query = "UPDATE PERFIL_MUSICO SET calificacion_promedio = ?, total_resenas = ? WHERE musico_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDouble(1, newAverage);
            stmt.setInt(2, newTotal);
            stmt.setInt(3, musicoId);
            stmt.executeUpdate();
        }
    }

    /**
     * Busca músicos con filtros opcionales.
     * @param ciudadId ID de la ciudad (puede ser null/0)
     * @param generoId ID del género (puede ser null/0)
     * @param minCalificacion Calificación mínima (puede ser null/0)
     * @param fechaEvento Fecha para verificar disponibilidad (puede ser null)
     */
    public List<PerfilMusico> search(Integer ciudadId, Integer generoId, Double minCalificacion, Timestamp fechaEvento) throws SQLException {
        List<PerfilMusico> resultados = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT p.* FROM PERFIL_MUSICO p " +
                        "LEFT JOIN MUSICO_GENERO mg ON p.musico_id = mg.musico_id " + // LEFT JOIN para no perder musicos sin genero si no se filtra
                        "WHERE p.perfil_visible = true "
        );

        List<Object> params = new ArrayList<>();

        if (ciudadId != null && ciudadId > 0) {
            sql.append("AND p.ubicacion_principal_id = ? ");
            params.add(ciudadId);
        }

        if (generoId != null && generoId > 0) {
            sql.append("AND mg.genero_id = ? ");
            params.add(generoId);
        }

        if (minCalificacion != null && minCalificacion > 0) {
            sql.append("AND p.calificacion_promedio >= ? ");
            params.add(minCalificacion);
        }

        if (fechaEvento != null) {
            sql.append("AND NOT EXISTS ( " +
                    "  SELECT 1 FROM BLOQUEO_AGENDA b " +
                    "  WHERE b.musico_id = p.musico_id " +
                    "  AND ? BETWEEN b.fecha_inicio AND b.fecha_fin " +
                    ") ");
            params.add(fechaEvento);
        }

        sql.append("ORDER BY p.calificacion_promedio DESC");

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapResultSetToPerfilMusico(rs));
                }
            }
        }
        return resultados;
    }
}