package com.clinica.clinica_citas.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Envía un código de verificación al correo del usuario
     */
    public void enviarCodigoVerificacion(String destinatario, String codigo) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(destinatario);
            message.setSubject("Código de verificación - Policlínico");
            message.setText(
                    "Hola,\n\n" +
                    "Has solicitado restablecer tu contraseña.\n\n" +
                    "Tu código de verificación es: " + codigo + "\n\n" +
                    "Este código es válido por 10 minutos.\n\n" +
                    "Si no solicitaste este cambio, ignora este correo.\n\n" +
                    "Saludos,\n" +
                    "Equipo Policlínico"
            );

            mailSender.send(message);
            System.out.println("✅ Correo enviado exitosamente a: " + destinatario);

        } catch (Exception e) {
            System.err.println("❌ Error al enviar correo: " + e.getMessage());
            throw new RuntimeException("Error al enviar el correo de verificación");
        }
    }

    /**
     * Envía confirmación de cambio de contraseña
     */
    public void enviarConfirmacionCambioPassword(String destinatario) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(destinatario);
            message.setSubject("Contraseña actualizada - Policlínico");
            message.setText(
                    "Hola,\n\n" +
                    "Tu contraseña ha sido actualizada exitosamente.\n\n" +
                    "Si no realizaste este cambio, por favor contacta con soporte inmediatamente.\n\n" +
                    "Saludos,\n" +
                    "Equipo Policlínico"
            );

            mailSender.send(message);
            System.out.println("✅ Correo de confirmación enviado a: " + destinatario);

        } catch (Exception e) {
            System.err.println("❌ Error al enviar correo de confirmación: " + e.getMessage());
            // No lanzamos excepción aquí porque el cambio de password ya se hizo
        }
    }
}
