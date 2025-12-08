package com.clinica.clinica_citas.service;

import com.clinica.clinica_citas.model.Pago;
import com.clinica.clinica_citas.repository.PagoRepository;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferencePaymentMethodsRequest;
import com.mercadopago.client.preference.PreferencePaymentTypeRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MercadoPagoService {

    @Value("${mercadopago.access-token}")
    private String accessToken;

    @Autowired
    private PagoRepository pagoRepository;

    /**
     * Genera una preferencia de pago en efectivo (ticket) en MercadoPago
     *
     * @param idCita ID de la cita a pagar
     * @param monto Monto a cobrar
     * @return Map con URL del ticket y preference ID
     * @throws MPException si hay error en MercadoPago
     * @throws MPApiException si hay error en la API de MercadoPago
     */
    @Transactional
    public Map<String, String> generarTicketPagoEfectivo(Integer idCita, BigDecimal monto) throws MPException, MPApiException {
        System.out.println("========================================");
        System.out.println("🟦 INICIANDO GENERACIÓN DE TICKET MERCADOPAGO");
        System.out.println("   ID Cita: " + idCita);
        System.out.println("   Monto: S/ " + monto);
        System.out.println("   Access Token (primeros 20 chars): " + (accessToken != null ? accessToken.substring(0, Math.min(20, accessToken.length())) + "..." : "NULL"));

        try {
            // Configurar SDK de MercadoPago
            MercadoPagoConfig.setAccessToken(accessToken);
            System.out.println("✅ Access Token configurado en MercadoPagoConfig");

            // Verificar que no exista ya un pago para esta cita
            if (pagoRepository.existsByIdCita(idCita)) {
                System.out.println("❌ Ya existe un pago para la cita " + idCita);
                throw new IllegalStateException("Ya existe un pago registrado para esta cita");
            }
            System.out.println("✅ No existe pago previo para esta cita");

            // Crear el item de la preferencia
            PreferenceItemRequest item = PreferenceItemRequest.builder()
                    .id("cita-" + idCita)
                    .title("Pago de cita médica #" + idCita)
                    .description("Consulta médica - Policlínico")
                    .quantity(1)
                    .unitPrice(monto)
                    .currencyId("PEN")
                    .build();

            List<PreferenceItemRequest> items = new ArrayList<>();
            items.add(item);
            System.out.println("✅ Item creado: " + item.getTitle() + " - S/ " + monto);

            // NO excluir tipos de pago - MercadoPago mostrará automáticamente PagoEfectivo para Perú
            PreferencePaymentMethodsRequest paymentMethods = PreferencePaymentMethodsRequest.builder()
                    .installments(1)
                    .build();
            System.out.println("✅ Métodos de pago configurados");

            // URLs de retorno - Leer variable de entorno para ngrok
            String baseUrl = System.getenv("NGROK_URL");
            if (baseUrl == null || baseUrl.isEmpty()) {
                baseUrl = "http://localhost:8080";
            }

            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success(baseUrl + "/pago/efectivo/exito")
                    .failure(baseUrl + "/pago/efectivo/error")
                    .pending(baseUrl + "/pago/efectivo/pendiente")
                    .build();
            System.out.println("✅ URLs de retorno configuradas con base: " + baseUrl);

            String webhookUrl = baseUrl + "/webhook/mercadopago";
            System.out.println("✅ Webhook URL: " + webhookUrl);

            // Crear la preferencia
            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .items(items)
                    .paymentMethods(paymentMethods)
                    .backUrls(backUrls)
                    .autoReturn("approved")
                    .externalReference("CITA-" + idCita)
                    .statementDescriptor("POLICLINICO_CITA")
                    .notificationUrl(webhookUrl)
                    .build();

            System.out.println("📤 Enviando solicitud a MercadoPago API...");

            // Crear preferencia en MercadoPago
            PreferenceClient client = new PreferenceClient();
            Preference preference = client.create(preferenceRequest);

            System.out.println("✅ Preferencia creada exitosamente");
            System.out.println("   Preference ID: " + preference.getId());
            System.out.println("   Init Point: " + preference.getInitPoint());
            System.out.println("   Sandbox Init Point: " + preference.getSandboxInitPoint());

            // Crear registro de pago en estado PENDIENTE
            Pago pago = new Pago();
            pago.setIdCita(idCita);
            pago.setMonto(monto);
            pago.setFecha(LocalDate.now());
            pago.setMetodoPago("Pago_Efectivo");
            pago.setEstadoPago("PENDIENTE");
            pago.setTransactionId(preference.getId());
            pago.setExternalReference("CITA-" + idCita);
            pago.setFechaLimite(LocalDate.now().plusDays(3));

            String ticketUrl = preference.getSandboxInitPoint() != null ?
                    preference.getSandboxInitPoint() : preference.getInitPoint();
            pago.setTicketUrl(ticketUrl);

            pagoRepository.save(pago);
            System.out.println("✅ Pago guardado en BD con estado PENDIENTE");

            // Retornar datos para el frontend
            Map<String, String> response = new HashMap<>();
            response.put("preferenceId", preference.getId());
            response.put("ticketUrl", ticketUrl);
            response.put("fechaLimite", pago.getFechaLimite().toString());

            System.out.println("✅ Respuesta preparada para frontend");
            System.out.println("========================================");

            return response;

        } catch (MPApiException e) {
            System.out.println("🔴 ERROR MPApiException:");
            System.out.println("   Status Code: " + e.getStatusCode());
            System.out.println("   Message: " + e.getMessage());
            System.out.println("   API Response: " + (e.getApiResponse() != null ? e.getApiResponse().getContent() : "null"));
            System.out.println("========================================");
            throw e;

        } catch (MPException e) {
            System.out.println("🔴 ERROR MPException:");
            System.out.println("   Message: " + e.getMessage());
            System.out.println("   Cause: " + (e.getCause() != null ? e.getCause().getMessage() : "null"));
            System.out.println("========================================");
            throw e;

        } catch (Exception e) {
            System.out.println("🔴 ERROR INESPERADO:");
            System.out.println("   Class: " + e.getClass().getName());
            System.out.println("   Message: " + e.getMessage());
            e.printStackTrace();
            System.out.println("========================================");
            throw e;
        }
    }

    /**
     * Procesa la notificación del webhook de MercadoPago
     *
     * @param paymentId ID del pago de MercadoPago
     * @throws MPException si hay error en MercadoPago
     * @throws MPApiException si hay error en la API
     */
    @Transactional
    public void procesarNotificacionPago(Long paymentId) throws MPException, MPApiException {
        // Configurar SDK
        MercadoPagoConfig.setAccessToken(accessToken);

        // Obtener información del pago
        PaymentClient client = new PaymentClient();
        Payment payment = client.get(paymentId);

        // Extraer external_reference para encontrar el pago en BD
        String externalReference = payment.getExternalReference();

        // Buscar pago en BD
        Pago pago = pagoRepository.findByExternalReference(externalReference)
                .orElseThrow(() -> new IllegalStateException("Pago no encontrado para external reference: " + externalReference));

        // Actualizar estado según status de MercadoPago
        String status = payment.getStatus();

        switch (status) {
            case "approved":
                pago.setEstadoPago("PAGADO");
                break;
            case "rejected":
            case "cancelled":
                pago.setEstadoPago("RECHAZADO");
                break;
            case "pending":
            case "in_process":
                pago.setEstadoPago("PENDIENTE");
                break;
            default:
                // Mantener estado actual
                break;
        }

        pagoRepository.save(pago);
    }

    /**
     * Consulta el estado de un pago por ID de cita
     *
     * @param idCita ID de la cita
     * @return Estado del pago
     */
    public String consultarEstadoPago(Integer idCita) {
        Pago pago = pagoRepository.findByIdCita(idCita)
                .orElse(null);

        if (pago == null) {
            return "NO_EXISTE";
        }

        return pago.getEstadoPago();
    }

    /**
     * Obtiene la información completa de un pago por ID de cita
     *
     * @param idCita ID de la cita
     * @return Información del pago
     */
    public Map<String, Object> obtenerInfoPago(Integer idCita) {
        Pago pago = pagoRepository.findByIdCita(idCita)
                .orElse(null);

        Map<String, Object> info = new HashMap<>();

        if (pago == null) {
            info.put("existe", false);
            return info;
        }

        info.put("existe", true);
        info.put("estado", pago.getEstadoPago());
        info.put("monto", pago.getMonto());
        info.put("metodoPago", pago.getMetodoPago());
        info.put("fechaLimite", pago.getFechaLimite());
        info.put("ticketUrl", pago.getTicketUrl());

        return info;
    }
}
