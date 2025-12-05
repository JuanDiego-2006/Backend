package org.example.service;

import org.example.models.Paquete;
import org.example.repository.PaqueteRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaqueteService {
    private final PaqueteRepository paqueteRepository;

    public PaqueteService(PaqueteRepository paqueteRepository) {
        this.paqueteRepository = paqueteRepository;
    }

    public Paquete createPackage(Paquete paquete) throws SQLException {
        paqueteRepository.save(paquete);
        return paquete;
    }

    public Paquete updatePackage(int paqueteId, Paquete paqueteData) throws SQLException {
        Paquete existingPaquete = paqueteRepository.findById(paqueteId);
        if (existingPaquete == null) {
            return null;
        }

        existingPaquete.setNombrePaquete(paqueteData.getNombrePaquete());
        existingPaquete.setDescripcion(paqueteData.getDescripcion());
        existingPaquete.setDuracionHoras(paqueteData.getDuracionHoras());
        existingPaquete.setPrecioBase(paqueteData.getPrecioBase());
        existingPaquete.setElementosIncluidos(paqueteData.getElementosIncluidos());
        existingPaquete.setActivo(paqueteData.isActivo());

        paqueteRepository.update(existingPaquete);
        return existingPaquete;
    }

    public boolean deletePackage(int paqueteId) throws SQLException {
        Paquete existingPaquete = paqueteRepository.findById(paqueteId);
        if (existingPaquete == null) {
            return false;
        }
        paqueteRepository.delete(paqueteId);
        return true;
    }

    public Paquete getPackageById(int paqueteId) throws SQLException {
        return paqueteRepository.findById(paqueteId);
    }

    public List<Paquete> getPackagesByMusician(int musicoId) throws SQLException {
        return paqueteRepository.findByMusicoId(musicoId);
    }

    public List<Paquete> searchPackages(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return paqueteRepository.findByDescription(keyword);
    }
}