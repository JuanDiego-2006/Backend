package org.example.service;

import org.example.models.ZonaServicio;
import org.example.repository.ZonaServicioRepository;

import java.sql.SQLException;

public class ZonaServicioService {
    private final ZonaServicioRepository repository;

    public ZonaServicioService(ZonaServicioRepository repository) {
        this.repository = repository;
    }

    public double getCostoTraslado(int musicoId, int ciudadId) throws SQLException {
        ZonaServicio zona = repository.findByMusicoAndCiudad(musicoId, ciudadId);
        if (zona != null) {
            return zona.getCostoTraslado();
        }
        return 0.0;
    }

    public void createZona(ZonaServicio zona) throws SQLException {
        repository.save(zona);
    }
}