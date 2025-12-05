package org.example.service;

public class EmailService {

    /**
     * Simula el envío de un correo con el código de reseteo.
     * En una aplicación real, aquí usarías JavaMail, SendGrid, etc.
     */
    public void sendPasswordResetEmail(String userEmail, String token) {
        System.out.println("=============================================");
        System.out.println("===== SIMULACIÓN DE ENVÍO DE CORREO =====");
        System.out.println("A: " + userEmail);
        System.out.println("Asunto: Tu código para restablecer la contraseña");
        System.out.println("Tu código es: " + token);
        System.out.println("Este código expira en 1 hora.");
        System.out.println("=============================================");
    }
}