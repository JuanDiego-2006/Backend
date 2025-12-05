package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.PerfilMusicoController;

public class PerfilMusicoRoutes {
    private final PerfilMusicoController perfilMusicoController;

    public PerfilMusicoRoutes(PerfilMusicoController perfilMusicoController) {
        this.perfilMusicoController = perfilMusicoController;
    }

    public void perfilMusico(Javalin app) {
        app.get("/musicians", perfilMusicoController::getAll);

        app.get("/musicians/{id}", perfilMusicoController::getById);

        app.post("/musicians", perfilMusicoController::create);

        app.put("/musicians/{id}", perfilMusicoController::update);

        app.post("/musicians/{id}/resources", perfilMusicoController::uploadSrc);

        app.post("/musicians/{id}/photo", perfilMusicoController::uploadProfileImage);

        app.get("/search/musicians", perfilMusicoController::search);

        app.get("/musicians/{id}/stats", perfilMusicoController::getStats);
    }
}