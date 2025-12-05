package org.example.controller;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.example.models.ZonaServicio;
import org.example.service.ZonaServicioService;

import java.sql.SQLException;
import java.util.Map;

public class ZonaServicioController {
    private final ZonaServicioService service;

    public ZonaServicioController(ZonaServicioService service) {
        this.service = service;
    }

    public void getCosto(Context ctx) {
        try {
            int musicoId = Integer.parseInt(ctx.pathParam("musico_id"));
            int ciudadId = Integer.parseInt(ctx.queryParam("ciudadId"));

            double costo = service.getCostoTraslado(musicoId, ciudadId);

            ctx.json(Map.of("musicoId", musicoId, "ciudadId", ciudadId, "costoTraslado", costo));

        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("IDs inválidos");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        }
    }

    public void create(Context ctx) {
        try {
            int musicoId = Integer.parseInt(ctx.pathParam("musico_id"));
            ZonaServicio zona = ctx.bodyAsClass(ZonaServicio.class);
            zona.setMusicoId(musicoId);

            service.createZona(zona);
            ctx.status(HttpStatus.CREATED).json(zona);
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            e.printStackTrace();
        }
    }
}