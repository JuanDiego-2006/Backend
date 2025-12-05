package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.CotizacionController;

public class CotizacionRoutes {
    private final CotizacionController controller;
    public CotizacionRoutes(CotizacionController controller) { this.controller = controller; }

    public void register(Javalin app) {
        app.post("/quotes", controller::create);
        app.get("/quotes/my-quotes", controller::getMyQuotes);
        app.put("/quotes/{id}", controller::updateStatus);
        app.post("/quotes/{id}/accept", controller::accept);
    }
}