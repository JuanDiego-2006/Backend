package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.ReseniaController;

public class ReseniaRoutes {
    private final ReseniaController controller;

    public ReseniaRoutes(ReseniaController controller) {
        this.controller = controller;
    }

    public void register(Javalin app) {
        app.post("/reviews", controller::create);

        app.get("/musicians/{musico_id}/reviews", controller::getByMusician);

        app.put("/reviews", controller::update);
    }
}
