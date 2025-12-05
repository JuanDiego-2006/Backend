package org.example.service;

import org.example.models.PerfilMusico;
import org.example.repository.ContratacionRepository;
import org.example.repository.PerfilMusicoRepository;
import org.example.repository.SolicitudCotizacionRepository;

import java.io.InputStream;

import java.sql.SQLException;
import java.util.Map;
import java.util.HashMap;
import java.sql.Timestamp;
import java.util.List;

public class PerfilMusicoService {
    private final PerfilMusicoRepository perfilMusicoRepository;
    private final CloudinaryService cloudinaryService; // Nueva dependencia

    private final SolicitudCotizacionRepository solicitudRepository;
    private final ContratacionRepository contratacionRepository;

    public PerfilMusicoService(PerfilMusicoRepository perfilMusicoRepository, CloudinaryService cloudinaryService, SolicitudCotizacionRepository solicitudRepository, ContratacionRepository contratacionRepository) {
        this.perfilMusicoRepository = perfilMusicoRepository;
        this.cloudinaryService = cloudinaryService;
        this.solicitudRepository = solicitudRepository;
        this.contratacionRepository = contratacionRepository;
    }

    public List<PerfilMusico> getAllMusicians() throws SQLException {
        return perfilMusicoRepository.findAll();
    }

    public PerfilMusico getMusicianById(int id) throws SQLException {
        return perfilMusicoRepository.findById(id);
    }

    public PerfilMusico createMusician(PerfilMusico perfil) throws SQLException {
        perfilMusicoRepository.save(perfil);
        return perfil;
    }

    public PerfilMusico updateMusician(int id, PerfilMusico perfilData) throws SQLException {
        PerfilMusico existingPerfil = perfilMusicoRepository.findById(id);
        if (existingPerfil == null) {
            return null;
        }
        existingPerfil.setNombreArtistico(perfilData.getNombreArtistico());
        existingPerfil.setDescripcion(perfilData.getDescripcion());
        existingPerfil.setUbicacionPrincipalId(perfilData.getUbicacionPrincipalId());
        existingPerfil.setFotoPerfilUrl(perfilData.getFotoPerfilUrl());
        existingPerfil.setPerfilVisible(perfilData.isPerfilVisible());

        perfilMusicoRepository.update(existingPerfil);
        return existingPerfil;
    }

    public String updateProfilePhoto(int musicoId, InputStream fileContent, String fileName) throws Exception {
        String publicId = "musico-profile/" + musicoId + "_" + System.currentTimeMillis();

        String newUrl = cloudinaryService.uploadFile(fileContent, publicId);

        PerfilMusico perfil = perfilMusicoRepository.findById(musicoId);
        if (perfil != null) {
            perfil.setFotoPerfilUrl(newUrl);
            perfilMusicoRepository.update(perfil);
        } else {
            throw new IllegalArgumentException("Perfil de músico no encontrado para actualizar foto.");
        }

        return newUrl;
    }

    public List<PerfilMusico> searchMusicians(String nombre, Integer ciudadId, Integer generoId, Double minRating, String fechaStr) throws SQLException {
        Timestamp fecha = null;
        if (fechaStr != null && !fechaStr.isEmpty()) {
            try {
                fecha = Timestamp.from(java.time.Instant.parse(fechaStr));
            } catch (Exception e) {
                System.out.println("Error parseando fecha: " + fechaStr);
            }
        }
        return perfilMusicoRepository.search(nombre, ciudadId, generoId, minRating, fecha);
    }

    public Map<String, Object> getMusicianStats(int musicoId) throws SQLException {
        Map<String, Object> stats = new HashMap<>();

        int totalSolicitudes = solicitudRepository.countByMusicoId(musicoId);
        int totalContratos = contratacionRepository.countByMusicianId(musicoId);

        PerfilMusico perfil = perfilMusicoRepository.findById(musicoId);
        double calificacion = (perfil != null) ? perfil.getCalificacionPromedio() : 0.0;

        int[] solicitudesPorMes = solicitudRepository.getRequestsByMonth(musicoId);
        int[] contratosPorMes = contratacionRepository.getContractsByMonth(musicoId);

        stats.put("solicitudesTotal", totalSolicitudes);
        stats.put("contratacionesTotal", totalContratos);
        stats.put("calificacion", calificacion);

        stats.put("solicitudesPorMes", solicitudesPorMes);
        stats.put("contratosPorMes", contratosPorMes);

        double conversion = (totalSolicitudes > 0) ? ((double) totalContratos / totalSolicitudes) * 100 : 0;
        stats.put("conversion", Math.round(conversion));

        return stats;
    }
}