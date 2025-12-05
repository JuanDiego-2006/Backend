package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.UserController;

public class UserRoutes {
    private final UserController userController;

    public UserRoutes(UserController userController) {
        this.userController = userController;
    }

    public void register(Javalin app) {
        app.get("/users", userController::getAll);
        app.post("/auth/register", userController::create);
        app.post("/auth/login", userController::auth);
        app.get("/users/{id}", userController::getById);
        app.put("/users/{id}", userController::update);
        app.put("/users/{id}/password", userController::changePassword);

        app.post("/auth/forgot-password", userController::requestPasswordReset);
        app.post("/auth/reset-password", userController::performPasswordReset);
    }
}