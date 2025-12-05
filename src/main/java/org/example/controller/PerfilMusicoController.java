package org.example.controller;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.example.models.PerfilMusico;
import org.example.service.PerfilMusicoService;

import io.javalin.http.UploadedFile;
import java.util.Map;

import java.sql.SQLException;
import java.util.List;

public class PerfilMusicoController {
    private final PerfilMusicoService perfilMusicoService;

    public PerfilMusicoController(PerfilMusicoService perfilMusicoService) {
        this.perfilMusicoService = perfilMusicoService;
    }

    public void getAll(Context ctx) {
        try {
            List<PerfilMusico> perfilMusicos = perfilMusicoService.getAllMusicians();
            ctx.json(perfilMusicos);
        } catch (SQLException e) {
            ctx.status(500).result("Error al obtener musicos");
            e.printStackTrace();
        }
    }

    public void getById(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            PerfilMusico perfil = perfilMusicoService.getMusicianById(id);
            if (perfil != null) {
                ctx.json(perfil);
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Perfil de músico no encontrado");
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        }
    }

    public void create(Context ctx) {
        try {
            PerfilMusico perfil = ctx.bodyAsClass(PerfilMusico.class);

            System.out.println("ID de Ubicación RECIBIDO: " + perfil.getUbicacionPrincipalId());

            PerfilMusico createdPerfil = perfilMusicoService.createMusician(perfil);
            ctx.status(HttpStatus.CREATED).json(createdPerfil);
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Error al crear el perfil");
            e.printStackTrace();
        }
    }

    public void update(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            PerfilMusico perfilData = ctx.bodyAsClass(PerfilMusico.class);
            PerfilMusico updatedPerfil = perfilMusicoService.updateMusician(id, perfilData);

            if (updatedPerfil != null) {
                ctx.json(updatedPerfil);
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Perfil no encontrado para actualizar");
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Error en los datos de entrada");
            e.printStackTrace();
        }
    }

    public void uploadProfileImage(Context ctx) {
        try {
            int musicoId = Integer.parseInt(ctx.pathParam("id"));
            UploadedFile uploadedFile = ctx.uploadedFile("file");

            if (uploadedFile == null || uploadedFile.content().available() == 0) {
                ctx.status(HttpStatus.BAD_REQUEST).result("No se encontró el archivo (asegúrate que el campo se llama 'file')");
                return;
            }

            String newUrl = perfilMusicoService.updateProfilePhoto(
                    musicoId,
                    uploadedFile.content(),
                    uploadedFile.filename()
            );
            ctx.status(HttpStatus.OK).json(Map.of("fotoPerfilUrl", newUrl));

        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de músico inválido");
        } catch (IllegalArgumentException e) {
            ctx.status(HttpStatus.NOT_FOUND).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error al subir la imagen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void uploadSrc(Context ctx) {
        ctx.status(HttpStatus.METHOD_NOT_ALLOWED).result("Usar POST /musicians/{id}/photo para la foto de perfil o /api/musicians/{musico_id}/resources para otros recursos.");
    }

    public void search(Context ctx) {
        try {
            String nombre = ctx.queryParam("nombre");

            String ciudadIdStr = ctx.queryParam("ciudadId");
            String generoIdStr = ctx.queryParam("generoId");
            String ratingStr = ctx.queryParam("rating");
            String fecha = ctx.queryParam("fecha");

            Integer ciudadId = (ciudadIdStr != null && !ciudadIdStr.isEmpty()) ? Integer.parseInt(ciudadIdStr) : null;
            Integer generoId = (generoIdStr != null && !generoIdStr.isEmpty()) ? Integer.parseInt(generoIdStr) : null;
            Double rating = (ratingStr != null && !ratingStr.isEmpty()) ? Double.parseDouble(ratingStr) : null;

            List<PerfilMusico> results = perfilMusicoService.searchMusicians(nombre, ciudadId, generoId, rating, fecha);
            ctx.json(results);

        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error en la búsqueda");
            e.printStackTrace();
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Parámetros inválidos");
            e.printStackTrace();
        }
    }

    public void getStats(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Map<String, Object> stats = perfilMusicoService.getMusicianStats(id);
            ctx.json(stats);
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error calculando estadísticas");
            e.printStackTrace();
        }
    }
}