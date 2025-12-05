package org.example.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import io.github.cdimascio.dotenv.Dotenv;

import java.io.IOException;
import java.io.InputStream; // Importante para recibir el archivo del controlador
import java.util.Map;

public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService() {
        Dotenv dotenv = Dotenv.load();

        System.out.println("------------------------------------------------");
        System.out.println("VERIFICANDO CREDENCIALES DE CLOUDINARY:");
        System.out.println("CLOUD_NAME: " + dotenv.get("CLOUDINARY_CLOUD_NAME"));
        System.out.println("API_KEY:    " + dotenv.get("CLOUDINARY_API_KEY"));
        System.out.println("API_SECRET: " + (dotenv.get("CLOUDINARY_API_SECRET") != null ? "**** (Presente)" : "NULL"));
        System.out.println("------------------------------------------------");

        cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", dotenv.get("CLOUDINARY_CLOUD_NAME"),
                "api_key",    dotenv.get("CLOUDINARY_API_KEY"),
                "api_secret", dotenv.get("CLOUDINARY_API_SECRET")
        ));
    }

    /**
     * Sube un archivo a Cloudinary.
     * @param fileStream Stream del archivo (desde Javalin UploadedFile)
     * @param fileName Nombre del archivo (opcional, para public_id)
     * @return La URL segura (HTTPS) del archivo subido.
     */
    public String uploadFile(InputStream fileStream, String fileName) throws IOException {
        Map params = ObjectUtils.asMap(
                "resource_type", "auto",
                "public_id", fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf('.')) : fileName // Opcional: usar nombre original
        );

        Map uploadResult = cloudinary.uploader().upload(fileStream.readAllBytes(), params);

        return (String) uploadResult.get("secure_url");
    }

    /**
     * Elimina un archivo de Cloudinary usando su Public ID.
     */
    public void deleteFile(String publicId) throws IOException {
        Map params = ObjectUtils.asMap("invalidate", true);
        cloudinary.uploader().destroy(publicId, params);
    }
}