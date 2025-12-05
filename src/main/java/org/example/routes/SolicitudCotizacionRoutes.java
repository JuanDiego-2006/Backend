package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.SolicitudCotizacionController;

public class SolicitudCotizacionRoutes {
    private final SolicitudCotizacionController controller;

    public SolicitudCotizacionRoutes(SolicitudCotizacionController controller) {
        this.controller = controller;
    }

    public void register(Javalin app) {
        app.post("/api/solicitudes", controller::create);

        app.get("/api/solicitudes/my-requests", controller::getMyRequests);

        app.put("/api/solicitudes/{id}/status", controller::updateStatus);
    }
}