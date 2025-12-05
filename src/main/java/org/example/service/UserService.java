package org.example.service;

import org.example.models.User;
import org.example.repository.UserRepository;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.text.DecimalFormat;

import java.sql.SQLException;
import java.util.List;
import java.util.Random;

public class UserService {
    private final UserRepository userRepo;
    private EmailService emailService;

    public boolean requestPasswordReset(String email) throws SQLException {
        User user = userRepo.findByEmail(email);

        if (user == null) {
            System.out.println("Intento de reseteo para email no existente: " + email);
            return true;
        }

        String token = new DecimalFormat("000000").format(new Random().nextInt(999999));
        Timestamp expiry = Timestamp.valueOf(LocalDateTime.now().plusHours(1));

        userRepo.setResetToken(user.getUsuarioId(), token, expiry);

        emailService.sendPasswordResetEmail(user.getEmail(), token);

        return true;
    }

    public boolean performPasswordReset(String token, String newPassword) throws SQLException {
        User user = userRepo.findByResetToken(token);

        if (user == null) {
            return false;
        }

        String newHashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        userRepo.updatePassword(user.getUsuarioId(), newHashedPassword);

        userRepo.clearResetToken(user.getUsuarioId());

        return true;
    }

    public UserService(UserRepository userRepo, EmailService emailService) {
        this.userRepo = userRepo;
        this.emailService = emailService;
    }

    public List<User> getAllUsers() throws SQLException {
        return userRepo.findAll();
    }

    public User getByIdUser(int idUser) throws SQLException {
        return userRepo.findByIdUser(idUser);
    }

    public void createUser(User user) throws SQLException {
        String hashedPassword = BCrypt.hashpw(user.getPasswordHash(), BCrypt.gensalt());
        user.setPasswordHash(hashedPassword);

        userRepo.save(user);
    }
    /**
     * Autentica a un usuario.
     * @param email El email del usuario.
     * @param plainPassword La contraseña en texto plano.
     * @return El objeto User si la autenticación es exitosa, de lo contrario null.
     * @throws SQLException Si hay un error de base de datos.
     */
    public User login(String email, String plainPassword) throws SQLException {
        User user = userRepo.findByEmail(email);

        if (user == null) {
            return null;
        }

        if (BCrypt.checkpw(plainPassword, user.getPasswordHash())) {
            return user;
        }

        return null;
    }
    /**
     * Actualiza los datos de un usuario existente.
     * @param id El ID del usuario a actualizar.
     * @param userData El objeto User con los nuevos datos.
     * @return El usuario actualizado.
     * @throws SQLException Si hay un error de base de datos.
     */
    public User updateUser(int id, User userData) throws SQLException {
        User existingUser = userRepo.findByIdUser(id);
        if (existingUser == null) {
            return null;
        }
        existingUser.setNombreCompleto(userData.getNombreCompleto());
        existingUser.setTelefono(userData.getTelefono());
        existingUser.setActivo(userData.isActivo());
        userRepo.update(existingUser);
        return existingUser;
    }
    /**
     * Intenta cambiar la contraseña de un usuario.
     * @param userId El ID del usuario.
     * @param oldPassword La contraseña actual (en texto plano).
     * @param newPassword La nueva contraseña (en texto plano).
     * @return true si el cambio fue exitoso, false en caso contrario.
     * @throws SQLException Si hay un error de base de datos.
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) throws SQLException {
        User user = userRepo.findByIdUserWithPassword(userId);
        if (user == null) {
            return false;
        }
        if (BCrypt.checkpw(oldPassword, user.getPasswordHash())) {
            String newHashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            userRepo.updatePassword(userId, newHashedPassword);
            return true;
        }
        return false;
    }
}