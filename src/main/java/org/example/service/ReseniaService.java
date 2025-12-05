package org.example.service;

import org.example.models.Resenia;
import org.example.models.dto.ReseniaDTO;
import org.example.repository.PerfilMusicoRepository;
import org.example.repository.ReseniaRepository;

import java.sql.SQLException;
import java.util.List;

public class ReseniaService {
    private final ReseniaRepository reseniaRepository;
    private final PerfilMusicoRepository perfilRepository;

    public ReseniaService(ReseniaRepository reseniaRepository, PerfilMusicoRepository perfilRepository) {
        this.reseniaRepository = reseniaRepository;
        this.perfilRepository = perfilRepository;
    }

    public void createResenia(Resenia resenia) throws SQLException, IllegalArgumentException {
        if (resenia.getCalificacion() < 1 || resenia.getCalificacion() > 5) {
            throw new IllegalArgumentException("La calificación debe estar entre 1 y 5");
        }

        if (reseniaRepository.existsByContratacion(resenia.getContratacionId())) {
            throw new IllegalArgumentException("Ya existe una reseña para esta contratación");
        }

        reseniaRepository.save(resenia);

        int musicoId = reseniaRepository.findMusicoIdByContratacion(resenia.getContratacionId());

        if (musicoId != -1) {
            double newAvg = reseniaRepository.getAverageRating(musicoId);
            int newTotal = reseniaRepository.getTotalReviews(musicoId);

            perfilRepository.updateRating(musicoId, newAvg, newTotal);
        }
    }

    public List<ReseniaDTO> getReviewsByMusico(int musicoId) throws SQLException {
        return reseniaRepository.findByMusicoId(musicoId);
    }

    public void updateResenia(Resenia reseniaUpdate) throws SQLException, IllegalArgumentException {
        if (reseniaUpdate.getCalificacion() < 1 || reseniaUpdate.getCalificacion() > 5) {
            throw new IllegalArgumentException("La calificación debe estar entre 1 y 5");
        }

        Resenia reseñaExistente = reseniaRepository.findById(reseniaUpdate.getReseniaId());
        if (reseñaExistente == null) {
            throw new IllegalArgumentException("La reseña que intentas editar no existe.");
        }

        reseniaRepository.update(reseniaUpdate);

        int musicoId = reseniaRepository.findMusicoIdByContratacion(reseñaExistente.getContratacionId());

        if (musicoId != -1) {
            double newAvg = reseniaRepository.getAverageRating(musicoId);
            int newTotal = reseniaRepository.getTotalReviews(musicoId);

            perfilRepository.updateRating(musicoId, newAvg, newTotal);
        }
    }
}