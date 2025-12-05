package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.BloqueoAgendaController;

public class BloqueoAgendaRoutes {
    private final BloqueoAgendaController controller;

    public BloqueoAgendaRoutes(BloqueoAgendaController controller) {
        this.controller = controller;
    }

    public void register(Javalin app) {
        app.get("/musicians/{musico_id}/agenda", controller::getAgenda);

        app.post("/agenda/blocks", controller::createBlock);

        app.delete("/agenda/blocks/{bloqueo_id}", controller::deleteBlock);
    }
}