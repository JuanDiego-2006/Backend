package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.ZonaServicioController;

public class ZonaServicioRoutes {
    private final ZonaServicioController controller;

    public ZonaServicioRoutes(ZonaServicioController controller) {
        this.controller = controller;
    }

    public void register(Javalin app) {
        app.get("/musicians/{musico_id}/zones/cost", controller::getCosto);

        app.post("/musicians/{musico_id}/zones", controller::create);
    }
}