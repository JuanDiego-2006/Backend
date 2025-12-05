package org.example.service;

import org.example.models.Recurso;
import org.example.repository.RecursoRepository;

import java.io.InputStream;

public class RecursoService {

    private final RecursoRepository recursoRepository;
    private final CloudinaryService cloudinaryService;

    public RecursoService(RecursoRepository recursoRepository, CloudinaryService cloudinaryService) {
        this.recursoRepository = recursoRepository;
        this.cloudinaryService = cloudinaryService;
    }

    public Recurso createResource(int musicoId, InputStream fileStream, String fileName, String mimeType, int tipoRecursoId) throws Exception {
        String url = cloudinaryService.uploadFile(fileStream, fileName);
        Recurso recurso = new Recurso();
        recurso.setMusicoId(musicoId);
        recurso.setTipoRecursoId(tipoRecursoId);
        recurso.setUrl(url);
        recurso.setOrden(0);
        recursoRepository.save(recurso);
        return recurso;
    }

    public boolean deleteResource(int recursoId) throws Exception {
        Recurso recurso = recursoRepository.findById(recursoId);
        if (recurso == null) {
            return false;
        }
        String publicId = extractPublicIdFromUrl(recurso.getUrl());
        if (publicId != null) {
            cloudinaryService.deleteFile(publicId);
        }
        recursoRepository.delete(recursoId);
        return true;
    }

    /**
     * Extrae el Public ID de una URL estándar de Cloudinary.
     * Ej: https://res.cloudinary.com/demo/image/upload/v1312461204/sample.jpg -> "sample"
     * Ej: .../upload/v1234/folder/imagen.png -> "folder/imagen"
     */
    private String extractPublicIdFromUrl(String url) {
        try {
            int uploadIndex = url.indexOf("/upload/");
            if (uploadIndex == -1) return null;

            String path = url.substring(uploadIndex + 8);

            if (path.matches("^v\\d+/.*")) {
                path = path.substring(path.indexOf("/") + 1);
            }
            int lastDot = path.lastIndexOf('.');
            if (lastDot != -1) {
                path = path.substring(0, lastDot);
            }

            return path;
        } catch (Exception e) {
            System.err.println("Error parseando URL de Cloudinary: " + url);
            return null;
        }
    }
}