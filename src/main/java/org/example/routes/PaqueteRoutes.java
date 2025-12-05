package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.PaqueteController;

public class PaqueteRoutes {
    private final PaqueteController paqueteController;

    public PaqueteRoutes(PaqueteController paqueteController) {
        this.paqueteController = paqueteController;
    }

    public void register(Javalin app) {
        app.post("/musicians/{musico_id}/packages", paqueteController::create);
        app.put("/packages/{paquete_id}", paqueteController::update);
        app.delete("/packages/{paquete_id}", paqueteController::delete);


        app.get("/api/packages/search", paqueteController::search);

        app.get("/musicians/{musico_id}/packages", paqueteController::getByMusicianId);

        app.get("/packages/{paquete_id}", paqueteController::getById);    }
}