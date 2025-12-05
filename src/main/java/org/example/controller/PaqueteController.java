package org.example.controller;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.example.models.Paquete;
import org.example.service.PaqueteService;

import java.sql.SQLException;
import java.util.List;

public class PaqueteController {
    private final PaqueteService paqueteService;

    public PaqueteController(PaqueteService paqueteService) {
        this.paqueteService = paqueteService;
    }

    public void create(Context ctx) {
        try {
            int musicoId = Integer.parseInt(ctx.pathParam("musico_id"));
            Paquete paquete = ctx.bodyAsClass(Paquete.class);
            paquete.setMusicoId(musicoId);

            Paquete createdPaquete = paqueteService.createPackage(paquete);
            ctx.status(HttpStatus.CREATED).json(createdPaquete);
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de músico inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Error en los datos de entrada");
            e.printStackTrace();
        }
    }

    public void update(Context ctx) {
        try {
            int paqueteId = Integer.parseInt(ctx.pathParam("paquete_id"));
            Paquete paqueteData = ctx.bodyAsClass(Paquete.class);

            Paquete updatedPaquete = paqueteService.updatePackage(paqueteId, paqueteData);

            if (updatedPaquete != null) {
                ctx.json(updatedPaquete);
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Paquete no encontrado");
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de paquete inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Error en los datos de entrada");
            e.printStackTrace();
        }
    }

    public void delete(Context ctx) {
        try {
            int paqueteId = Integer.parseInt(ctx.pathParam("paquete_id"));
            boolean deleted = paqueteService.deletePackage(paqueteId);
            if (deleted) {
                ctx.status(HttpStatus.NO_CONTENT);
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Paquete no encontrado");
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de paquete inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        }
    }

    public void getById(Context ctx) {
        try {
            int paqueteId = Integer.parseInt(ctx.pathParam("paquete_id"));
            Paquete paquete = paqueteService.getPackageById(paqueteId);
            if (paquete != null) {
                ctx.json(paquete);
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Paquete no encontrado");
            }
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de paquete inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        }
    }

    public void getByMusicianId(Context ctx) {
        try {
            int musicoId = Integer.parseInt(ctx.pathParam("musico_id"));
            List<Paquete> paquetes = paqueteService.getPackagesByMusician(musicoId);
            ctx.json(paquetes);
        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de músico inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        }
    }

    public void search(Context ctx) {
        try {
            String query = ctx.queryParam("q");
            if (query == null) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Falta el parámetro 'q'");
                return;
            }
            List<Paquete> resultados = paqueteService.searchPackages(query);
            ctx.json(resultados);
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error buscando paquetes");
            e.printStackTrace();
        }
    }
}