package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.ContratacionController;

public class ContratacionRoutes {
    private final ContratacionController controller;
    public ContratacionRoutes(ContratacionController controller) { this.controller = controller; }

    public void register(Javalin app) {
        app.get("/contracts/my-contracts", controller::getMyContracts);
        app.post("/contracts/{id}/confirm-payment", controller::confirmPayment);
        app.post("/contracts/{id}/register-payment", controller::registerPayment);

        app.get("/contracts/{id}/details", controller::getByIdFull);
    }
}