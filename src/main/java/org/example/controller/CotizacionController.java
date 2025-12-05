package org.example.controller;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.example.models.Contratacion;
import org.example.models.Cotizacion;
import org.example.service.CotizacionService;

import java.util.List;
import java.util.Map;

public class CotizacionController {
    private final CotizacionService service;

    public CotizacionController(CotizacionService service) {
        this.service = service;
    }

    public void create(Context ctx) {
        try {
            Cotizacion cot = ctx.bodyAsClass(Cotizacion.class);
            service.createQuote(cot);
            ctx.status(HttpStatus.CREATED).json(cot);
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR).result("Error creando cotización");
            e.printStackTrace();
        }
    }

    public void getMyQuotes(Context ctx) {
        try {
            int userId = 1;
            int userType = 2;

            List<Cotizacion> list;
            if (userType == 2) list = service.getQuotesForMusico(userId);
            else list = service.getQuotesForCliente(userId);

            ctx.json(list);
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            e.printStackTrace();
        }
    }

    public void accept(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Contratacion contrato = service.acceptQuote(id);
            ctx.status(HttpStatus.CREATED).json(contrato);
        } catch (IllegalStateException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
            e.printStackTrace();
        }
    }

    public void updateStatus(Context ctx) {
        try {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Map<String, String> body = ctx.bodyAsClass(Map.class);
            String action = body.get("action");

            if ("REJECT".equals(action)) {
                service.rejectQuote(id);
                ctx.status(HttpStatus.OK).result("Cotización rechazada");
            } else {
                ctx.status(HttpStatus.BAD_REQUEST).result("Acción no soportada");
            }
        } catch (Exception e) {
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}