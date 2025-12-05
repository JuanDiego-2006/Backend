package org.example.controller;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import org.example.service.CatalogoService;

public class CatalogoController {
    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    public void getUserTypes(Context ctx) {
        try { ctx.json(service.getUserTypes()); } catch (Exception e) { ctx.status(500); e.printStackTrace(); }
    }

    public void getGenres(Context ctx) {
        try { ctx.json(service.getGenres()); } catch (Exception e) { ctx.status(500); e.printStackTrace(); }
    }

    public void getCities(Context ctx) {
        try { ctx.json(service.getCities()); } catch (Exception e) { ctx.status(500); e.printStackTrace(); }
    }

    public void getContractStatuses(Context ctx) {
        try { ctx.json(service.getContractStatuses()); } catch (Exception e) { ctx.status(500); e.printStackTrace(); }
    }

    public void getQuoteStatuses(Context ctx) {
        try { ctx.json(service.getQuoteStatuses()); } catch (Exception e) { ctx.status(500); e.printStackTrace(); }
    }
}