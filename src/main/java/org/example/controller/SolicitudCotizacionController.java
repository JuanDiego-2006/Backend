package org.example.controller;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.example.models.SolicitudCotizacion;
import org.example.service.SolicitudCotizacionService;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class SolicitudCotizacionController {

    private final SolicitudCotizacionService solicitudService;

    public SolicitudCotizacionController(SolicitudCotizacionService solicitudService) {
        this.solicitudService = solicitudService;
    }

    /**
     * POST /api/solicitudes
     * Un cliente crea una solicitud.
     */
    public void create(Context ctx) {
        try {
            SolicitudCotizacion solicitud = ctx.bodyAsClass(SolicitudCotizacion.class);
            SolicitudCotizacion nuevaSolicitud = solicitudService.createSolicitud(solicitud);
            ctx.status(HttpStatus.CREATED).json(nuevaSolicitud);

        } catch (IllegalArgumentException e) {
            ctx.status(HttpStatus.CONFLICT).result(e.getMessage()); // 409 Conflict
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Datos de solicitud inválidos");
            e.printStackTrace();
        }
    }

    public void getMyRequests(Context ctx) {
        try {
            String userIdStr = ctx.queryParam("userId");
            String userTypeStr = ctx.queryParam("userType");

            if (userIdStr == null || userTypeStr == null) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Faltan parámetros userId o userType");
                return;
            }

            int userId = Integer.parseInt(userIdStr);
            int userType = Integer.parseInt(userTypeStr);

            List<SolicitudCotizacion> solicitudes;

            if (userType == 1) {
                solicitudes = solicitudService.getSolicitudesForCliente(userId);
            } else if (userType == 2) {
                solicitudes = solicitudService.getSolicitudesForMusico(userId);
            } else {
                ctx.status(HttpStatus.FORBIDDEN).result("Rol de usuario no válido");
                return;
            }

            ctx.json(solicitudes);

        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("IDs deben ser números");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        }
    }

    /**
     * PUT /api/solicitudes/{id}/status
     * Actualiza el estado de una solicitud (ej. músico la marca como "VISTA")
     */
    public void updateStatus(Context ctx) {
        try {
            int solicitudId = Integer.parseInt(ctx.pathParam("id"));
            Map<String, Integer> body = ctx.bodyAsClass(Map.class);
            int nuevoEstadoId = body.get("estadoId");

            boolean success = solicitudService.updateSolicitudStatus(solicitudId, nuevoEstadoId);
            if (success) {
                ctx.status(HttpStatus.OK).result("Estado actualizado");
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Solicitud no encontrada");
            }

        } catch (NumberFormatException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("ID de solicitud inválido");
        } catch (SQLException e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error de base de datos");
            e.printStackTrace();
        } catch (Exception e) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Datos de entrada inválidos (se espera {'estadoId': X})");
            e.printStackTrace();
        }
    }
}