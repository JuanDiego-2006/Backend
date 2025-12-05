package org.example.controller;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.example.models.BloqueoAgenda;
import org.example.models.dto.AgendaItem;
import org.example.service.BloqueoAgendaService;

import java.sql.SQLException;
import java.util.List;

public class BloqueoAgendaController {

    private final BloqueoAgendaService bloqueoAgendaService;

    public BloqueoAgendaController(BloqueoAgendaService bloqueoAgendaService) {
        this.bloqueoAgendaService = bloqueoAgendaService;
    }

    public void getAgenda(Context ctx) {
        try {
            int musicoId = Integer.parseInt(ctx.pathParam("musico_id"));
            List<AgendaItem> agenda = bloqueoAgendaService.getFullAgenda(musicoId);
            ctx.json(agenda);
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de músico inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        }
    }

    public void createBlock(Context ctx) {
        try {
            BloqueoAgenda bloqueo = ctx.bodyAsClass(BloqueoAgenda.class);
            BloqueoAgenda created = bloqueoAgendaService.createBlock(bloqueo);
            ctx.status(HttpStatus.CREATED).json(created);
        } catch (IllegalArgumentException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result(e.getMessage());
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error al guardar el bloqueo");
            e.printStackTrace();
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Datos inválidos");
            e.printStackTrace();
        }
    }

    public void deleteBlock(Context ctx) {
        try {
            int bloqueoId = Integer.parseInt(ctx.pathParam("bloqueo_id"));
            boolean deleted = bloqueoAgendaService.deleteBlock(bloqueoId);
            if (deleted) {
                ctx.status(HttpStatus.NO_CONTENT);
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Bloqueo no encontrado");
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de bloqueo inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        }
    }
}