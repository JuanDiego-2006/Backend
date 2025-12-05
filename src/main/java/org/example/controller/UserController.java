package org.example.controller;

import java.util.Map;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.example.models.User;
import org.example.service.UserService;

import java.sql.SQLException;
import java.util.List;

public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public void create(Context ctx) {
        try {
            User user = ctx.bodyAsClass(User.class);
            userService.createUser(user);
            ctx.status(201).result("Usuario creado");
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                ctx.status(409).result("El correo electrónico ya está registrado"); // 409 Conflict
            } else {
                ctx.status(500).result("Error interno de la base de datos");
                e.printStackTrace(); // ¡Importante para depurar!
            }
        } catch (Exception e) {
            ctx.status(400).result("Datos de solicitud inválidos");
            e.printStackTrace();
        }
    }

    public void auth(Context ctx) {
        try {
            User loginAttempt = ctx.bodyAsClass(User.class);
            String email = loginAttempt.getEmail();
            String plainPassword = loginAttempt.getPasswordHash();
            if (email == null || plainPassword == null) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Email y contraseña requeridos");
                return;
            }
            User authenticatedUser = userService.login(email, plainPassword);

            if (authenticatedUser != null) {
                authenticatedUser.setPasswordHash(null);
                ctx.json(authenticatedUser);
            } else {
                ctx.status(HttpStatus.UNAUTHORIZED).result("Credenciales inválidas");
            }

        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error en el servidor durante el login");
            e.printStackTrace();
        }
    }

    public void getAll(Context ctx) {
        try {
            List<User> users = userService.getAllUsers();
            ctx.json(users);
        } catch (SQLException e) {
            ctx.status(500).result("Error al obtener usuarios");
        }
    }

    public void getById(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            User user = userService.getByIdUser(id);
            if (user != null) {
                ctx.json(user);
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Usuario no encontrado");
            }
        } catch (Exception e) {
            ctx.status(404).result("Error al obtener usuarios");
        }
    }

    public void update(Context ctx){
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));

            User userUpdates = ctx.bodyAsClass(User.class);

            User updatedUser = userService.updateUser(id, userUpdates);

            if (updatedUser != null) {
                ctx.json(updatedUser);
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Usuario no encontrado para actualizar");
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de usuario inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos al actualizar usuario");
            e.printStackTrace();
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Error en los datos de entrada");
            e.printStackTrace();
        }
    }

    public void changePassword(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));

            Map<String, String> passwords = ctx.bodyAsClass(Map.class);
            String oldPassword = passwords.get("oldPassword");
            String newPassword = passwords.get("newPassword");

            if (oldPassword == null || newPassword == null) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Se requieren 'oldPassword' y 'newPassword'");
                return;
            }

            boolean success = userService.changePassword(id, oldPassword, newPassword);

            if (success) {
                ctx.status(HttpStatus.OK).result("Contraseña actualizada correctamente");
            } else {
                ctx.status(HttpStatus.UNAUTHORIZED).result("No se pudo actualizar la contraseña. Verifique sus datos.");
            }

        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de usuario inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos al cambiar contraseña");
            e.printStackTrace();
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Error en los datos de entrada");
            e.printStackTrace();
        }
    }

    public void requestPasswordReset(Context ctx) {
        try {
            Map<String, String> body = ctx.bodyAsClass(Map.class);
            String email = body.get("email");

            if (email == null || email.isEmpty()) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Email requerido");
                return;
            }

            userService.requestPasswordReset(email);

            ctx.status(HttpStatus.OK).result("Si tu correo está registrado, recibirás un código de reseteo.");

        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error procesando la solicitud");
            e.printStackTrace();
        }
    }

    /**
     * POST /auth/reset-password
     * Recibe el código (token) y la nueva contraseña.
     */
    public void performPasswordReset(Context ctx) {
        try {
            Map<String, String> body = ctx.bodyAsClass(Map.class);
            String token = body.get("code");
            String newPassword = body.get("newPassword");

            if (token == null || newPassword == null) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Se requieren 'code' y 'newPassword'");
                return;
            }

            boolean success = userService.performPasswordReset(token, newPassword);

            if (success) {
                ctx.status(HttpStatus.OK).result("Contraseña actualizada con éxito.");
            } else {
                ctx.status(HttpStatus.BAD_REQUEST).result("Código inválido o expirado.");
            }

        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error procesando la solicitud");
            e.printStackTrace();
        }
    }
}