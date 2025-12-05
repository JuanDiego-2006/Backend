package org.example.controller;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import io.javalin.http.UploadedFile;
import org.example.models.Recurso;
import org.example.service.RecursoService;

public class RecursoController {

    private final RecursoService recursoService;

    public RecursoController(RecursoService recursoService) {
        this.recursoService = recursoService;
    }

    public void create(Context ctx) {
        try {
            int musicoId = Integer.parseInt(ctx.pathParam("musico_id"));

            UploadedFile uploadedFile = ctx.uploadedFile("file");
            int tipoRecursoId = Integer.parseInt(ctx.formParam("tipoRecursoId"));

            if (uploadedFile == null) {
                ctx.status(HttpStatus.BAD_REQUEST).result("No se encontró el archivo (debe llamarse 'file')");
                return;
            }

            Recurso recurso = recursoService.createResource(
                    musicoId,
                    uploadedFile.content(),
                    uploadedFile.filename(),
                    uploadedFile.contentType(),
                    tipoRecursoId
            );

            ctx.status(HttpStatus.CREATED).json(recurso);

        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de músico o tipoRecursoId inválido");
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error al subir el recurso");
            e.printStackTrace();
        }
    }

    public void delete(Context ctx) {
        try {
            int recursoId = Integer.parseInt(ctx.pathParam("recurso_id"));
            boolean deleted = recursoService.deleteResource(recursoId);
            if (deleted) {
                ctx.status(HttpStatus.NO_CONTENT);
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Recurso no encontrado");
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de recurso inválido");
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error al eliminar el recurso");
            e.printStackTrace();
        }
    }
}