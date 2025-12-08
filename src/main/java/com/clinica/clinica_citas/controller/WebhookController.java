package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.service.MercadoPagoService;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/webhook")
public class WebhookController {

    @Autowired
    private MercadoPagoService mercadoPagoService;

    /**
     * Webhook para recibir notificaciones de MercadoPago
     * Este endpoint es llamado automáticamente por MercadoPago cuando cambia el estado de un pago
     *
     * IMPORTANTE: En producción, este endpoint debe estar expuesto públicamente
     * Puedes usar ngrok para testear en local: ngrok http 8080
     * Luego configurar la URL en MercadoPago: https://tu-url.ngrok.io/webhook/mercadopago
     *
     * @param body Datos enviados por MercadoPago
     * @return 200 OK si se procesó correctamente
     */
    @PostMapping("/mercadopago")
    public ResponseEntity<String> recibirNotificacionMercadoPago(@RequestBody Map<String, Object> body) {
        try {
            System.out.println("=== WEBHOOK MERCADOPAGO ===");
            System.out.println("Body recibido: " + body);

            // MercadoPago envía el tipo de notificación
            String tipo = (String) body.get("type");

            // Solo procesar notificaciones de pago
            if ("payment".equals(tipo)) {
                // Extraer el ID del pago
                Map<String, Object> data = (Map<String, Object>) body.get("data");
                Long paymentId = Long.parseLong(data.get("id").toString());

                System.out.println("Procesando pago ID: " + paymentId);

                // Procesar la notificación
                mercadoPagoService.procesarNotificacionPago(paymentId);

                System.out.println("Pago procesado exitosamente");

                return ResponseEntity.ok("Notificación procesada");

            } else {
                System.out.println("Tipo de notificación no es 'payment': " + tipo);
                return ResponseEntity.ok("Tipo de notificación ignorado");
            }

        } catch (MPException | MPApiException e) {
            System.err.println("Error al procesar webhook de MercadoPago: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());

        } catch (Exception e) {
            System.err.println("Error inesperado en webhook: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error inesperado");
        }
    }
}
