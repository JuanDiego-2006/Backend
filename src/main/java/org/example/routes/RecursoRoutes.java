package org.example.routes;

import io.javalin.Javalin;
import org.example.controller.RecursoController; // Importar

public class RecursoRoutes {
    private final RecursoController recursoController;

    public RecursoRoutes(RecursoController recursoController) {
        this.recursoController = recursoController;
    }

    public void register(Javalin app) {
        app.post("/api/musicians/{musico_id}/resources", recursoController::create);
        app.delete("/api/resources/{recurso_id}", recursoController::delete);
    }
}