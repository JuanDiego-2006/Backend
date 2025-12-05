package org.example.repository;


import org.example.DBConfig.DBConfig;
import org.example.models.User;

import java.sql.Timestamp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String query = "SELECT * FROM USUARIO";
        try (
                Connection conn = DBConfig.getDataSource().getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                User u = new User();
                u.setUsuarioId(rs.getInt("usuario_id"));
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setEmail(rs.getString("email"));
                u.setTelefono(rs.getString("telefono"));
                u.setTipoUsuarioId(rs.getInt("tipo_usuario_id"));
                u.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                u.setActivo(rs.getBoolean("activo"));
                users.add(u);
            }
        }
        return users;
    }

    public User findByIdUser(int idUser) throws SQLException {
        User user = null;
        String query = "SELECT usuario_id, nombre_completo, email, telefono, tipo_usuario_id, fecha_registro, activo FROM USUARIO WHERE usuario_id = ?";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, idUser);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user = new User();
                    user.setUsuarioId(rs.getInt("usuario_id"));
                    user.setNombreCompleto(rs.getString("nombre_completo"));
                    user.setEmail(rs.getString("email"));
                    user.setTelefono(rs.getString("telefono"));
                    user.setTipoUsuarioId(rs.getInt("tipo_usuario_id"));
                    user.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                    user.setActivo(rs.getBoolean("activo"));
                    // No estamos seleccionando el password_hash a propósito por seguridad
                }
            }
        }

        return user;
    }

    public User findByEmail(String email) throws SQLException {
        User user = null;
        String query = "SELECT * FROM USUARIO WHERE email = ?";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user = new User();
                    user.setUsuarioId(rs.getInt("usuario_id"));
                    user.setNombreCompleto(rs.getString("nombre_completo"));
                    user.setEmail(rs.getString("email"));
                    user.setTelefono(rs.getString("telefono"));
                    user.setTipoUsuarioId(rs.getInt("tipo_usuario_id"));
                    user.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                    user.setActivo(rs.getBoolean("activo"));
                    user.setPasswordHash(rs.getString("password_hash"));
                }
            }
        }
        return user;
    }

    public void save(User user) throws SQLException {
        String query = "INSERT INTO USUARIO (nombre_completo, email, telefono, password_hash, tipo_usuario_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, user.getNombreCompleto());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getTelefono());
            stmt.setString(4, user.getPasswordHash());
            stmt.setInt(5, user.getTipoUsuarioId());
            stmt.executeUpdate();
        }
    }

    /**
     * Actualiza un usuario en la base de datos.
     * @param user El objeto User con los datos actualizados.
     * @throws SQLException Si hay un error de base de datos.
     */
    public void update(User user) throws SQLException {
        String query = "UPDATE USUARIO SET nombre_completo = ?, telefono = ?, activo = ? WHERE usuario_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, user.getNombreCompleto());
            stmt.setString(2, user.getTelefono());
            stmt.setBoolean(3, user.isActivo());
            stmt.setInt(4, user.getUsuarioId());
            stmt.executeUpdate();
        }
    }
    public User findByIdUserWithPassword(int idUser) throws SQLException {
        User user = null;
        String query = "SELECT * FROM USUARIO WHERE usuario_id = ?";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, idUser);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user = new User();
                    user.setUsuarioId(rs.getInt("usuario_id"));
                    user.setNombreCompleto(rs.getString("nombre_completo"));
                    user.setEmail(rs.getString("email"));
                    user.setTelefono(rs.getString("telefono"));
                    user.setTipoUsuarioId(rs.getInt("tipo_usuario_id"));
                    user.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                    user.setActivo(rs.getBoolean("activo"));
                    user.setPasswordHash(rs.getString("password_hash"));
                }
            }
        }
        return user;
    }

    public void updatePassword(int userId, String newPasswordHash) throws SQLException {
        String query = "UPDATE USUARIO SET password_hash = ? WHERE usuario_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, newPasswordHash);
            stmt.setInt(2, userId);

            stmt.executeUpdate();
        }
    }

    /**
     * Guarda el token de reseteo y su expiración para un usuario.
     */
    public void setResetToken(int userId, String token, Timestamp expiry) throws SQLException {
        String query = "UPDATE USUARIO SET reset_token = ?, reset_token_expiry = ? WHERE usuario_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, token);
            stmt.setTimestamp(2, expiry);
            stmt.setInt(3, userId);
            stmt.executeUpdate();
        }
    }

    /**
     * Busca un usuario por un token de reseteo VÁLIDO (que no haya expirado).
     */
    public User findByResetToken(String token) throws SQLException {
        User user = null;
        String query = "SELECT * FROM USUARIO WHERE reset_token = ? AND reset_token_expiry > NOW()";

        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, token);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user = new User();
                    user.setUsuarioId(rs.getInt("usuario_id"));
                    user.setNombreCompleto(rs.getString("nombre_completo"));
                    user.setEmail(rs.getString("email"));
                    user.setTelefono(rs.getString("telefono"));
                    user.setTipoUsuarioId(rs.getInt("tipo_usuario_id"));
                    user.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                    user.setActivo(rs.getBoolean("activo"));
                    user.setPasswordHash(rs.getString("password_hash"));
                }
            }
        }
        return user;
    }

    /**
     * Limpia el token de reseteo después de usarlo.
     */
    public void clearResetToken(int userId) throws SQLException {
        String query = "UPDATE USUARIO SET reset_token = NULL, reset_token_expiry = NULL WHERE usuario_id = ?";
        try (Connection conn = DBConfig.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }
}