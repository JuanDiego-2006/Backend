package org.example.controller;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.example.models.Contratacion;
import org.example.service.ContratacionService;

import java.util.List;
import java.util.Map;

public class ContratacionController {
    private final ContratacionService service;

    public ContratacionController(ContratacionService service) {
        this.service = service;
    }

    public void getMyContracts(Context ctx) {
        try {
            String userIdStr = ctx.queryParam("userId");
            String userTypeStr = ctx.queryParam("userType");

            if (userIdStr == null || userTypeStr == null) {
                ctx.status(HttpStatus.BAD_REQUEST).result("Faltan parámetros de usuario");
                return;
            }

            int userId = Integer.parseInt(userIdStr);
            int userType = Integer.parseInt(userTypeStr);

            List<Contratacion> list = service.getContracts(userId, userType);
            ctx.json(list);
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            e.printStackTrace();
        }
    }

    public void confirmPayment(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Map<String, String> body = ctx.bodyAsClass(Map.class);
            String ref = body.get("referenciaPago");

            service.confirmPayment(id, ref);
            ctx.status(HttpStatus.OK).result("Pago confirmado y fecha bloqueada");
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error al confirmar pago");
            e.printStackTrace();
        }
    }

    public void registerPayment(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id")); // ID del contrato
            Map<String, String> body = ctx.bodyAsClass(Map.class);
            String ref = body.get("referenciaPago");

            if(ref == null || ref.isEmpty()){
                ctx.status(HttpStatus.BAD_REQUEST).result("Referencia requerida");
                return;
            }

            service.registrarPagoCliente(id, ref);
            ctx.status(HttpStatus.OK).result("Pago registrado. Esperando confirmación del músico.");
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error al registrar pago");
            e.printStackTrace();
        }
    }

    public void getByIdFull(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Map<String, Object> detalle = service.getContratoDetalle(id);

            if (detalle != null) {
                ctx.json(detalle);
            } else {
                ctx.status(HttpStatus.NOT_FOUND).result("Contrato no encontrado");
            }
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            e.printStackTrace();
        }
    }
}