package org.example.controller;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.example.models.Resenia;
import org.example.models.dto.ReseniaDTO;
import org.example.service.ReseniaService;

import java.sql.SQLException;
import java.util.List;

public class ReseniaController {
    private final ReseniaService reseniaService;

    public ReseniaController(ReseniaService reseniaService) {
        this.reseniaService = reseniaService;
    }

    public void create(Context ctx) {
        try {
            Resenia resenia = ctx.bodyAsClass(Resenia.class);
            reseniaService.createResenia(resenia);
            ctx.status(HttpStatus.CREATED).result("Reseña publicada con éxito");
        } catch (IllegalArgumentException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result(e.getMessage());
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        }
    }

    public void getByMusician(Context ctx) {
        try {
            int musicoId = Integer.parseInt(ctx.pathParam("musico_id"));
            List<ReseniaDTO> reviews = reseniaService.getReviewsByMusico(musicoId);
            ctx.json(reviews);
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de músico inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error obteniendo reseñas");
            e.printStackTrace();
        }
    }

    public void update(Context ctx) {
        try {
            Resenia resenia = ctx.bodyAsClass(Resenia.class);

            if (resenia.getReseniaId() == 0) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Se requiere el ID de la reseña");
                return;
            }

            reseniaService.updateResenia(resenia);
            ctx.status(HttpStatus.OK).result("Reseña actualizada y promedio recalculado");

        } catch (IllegalArgumentException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result(e.getMessage());
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        }
    }
}