package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.CatalogoController;

public class CatalogoRoutes {
    private final CatalogoController controller;

    public CatalogoRoutes(CatalogoController controller) {
        this.controller = controller;
    }

    public void register(Javalin app) {
        app.get("/catalog/user-types", controller::getUserTypes);
        app.get("/catalog/genres", controller::getGenres);
        app.get("/catalog/cities", controller::getCities);
        app.get("/catalog/contract-statuses", controller::getContractStatuses);
        app.get("/catalog/quote-statuses", controller::getQuoteStatuses);
    }
}