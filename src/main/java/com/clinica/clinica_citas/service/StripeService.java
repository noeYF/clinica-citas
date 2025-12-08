package com.clinica.clinica_citas.service;

import com.clinica.clinica_citas.model.Pago;
import com.clinica.clinica_citas.repository.PagoRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class StripeService {

    @Value("${stripe.api.secret-key}")
    private String stripeSecretKey;

    @Autowired
    private PagoRepository pagoRepository;

    /**
     * Crea un PaymentIntent de Stripe para procesar un pago con tarjeta
     *
     * @param idCita ID de la cita a pagar
     * @param monto Monto a cobrar
     * @return Map con clientSecret y paymentIntentId
     * @throws StripeException si hay error en Stripe
     */
    @Transactional
    public Map<String, String> crearPaymentIntent(Integer idCita, BigDecimal monto) throws StripeException {
        // Inicializar Stripe con la API key
        Stripe.apiKey = stripeSecretKey;

        // Verificar que no exista ya un pago para esta cita
        if (pagoRepository.existsByIdCita(idCita)) {
            throw new IllegalStateException("Ya existe un pago registrado para esta cita");
        }

        // Convertir monto a centavos (Stripe trabaja en centavos)
        long amountInCents = monto.multiply(BigDecimal.valueOf(100)).longValue();

        // Crear parámetros del PaymentIntent
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency("pen") // Soles peruanos
                .addPaymentMethodType("card")
                .putMetadata("id_cita", idCita.toString())
                .setDescription("Pago de cita médica #" + idCita)
                .build();

        // Crear PaymentIntent en Stripe
        PaymentIntent paymentIntent = PaymentIntent.create(params);

        // Crear registro de pago en estado PENDIENTE
        Pago pago = new Pago();
        pago.setIdCita(idCita);
        pago.setMonto(monto);
        pago.setFecha(LocalDate.now());
        pago.setMetodoPago("TARJETA");
        pago.setEstadoPago("PENDIENTE");
        pago.setTransactionId(paymentIntent.getId());
        pago.setExternalReference("STRIPE-" + paymentIntent.getId());

        pagoRepository.save(pago);

        // Retornar datos necesarios para el frontend
        Map<String, String> response = new HashMap<>();
        response.put("clientSecret", paymentIntent.getClientSecret());
        response.put("paymentIntentId", paymentIntent.getId());

        return response;
    }

    /**
     * Confirma el pago y actualiza el estado en la base de datos
     *
     * @param paymentIntentId ID del PaymentIntent de Stripe
     * @return true si el pago fue exitoso
     * @throws StripeException si hay error en Stripe
     */
    @Transactional
    public boolean confirmarPago(String paymentIntentId) throws StripeException {
        // Inicializar Stripe con la API key
        Stripe.apiKey = stripeSecretKey;

        // Recuperar el PaymentIntent de Stripe
        PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);

        // Buscar el pago en nuestra base de datos
        Pago pago = pagoRepository.findByTransactionId(paymentIntentId)
                .orElseThrow(() -> new IllegalStateException("Pago no encontrado para transaction ID: " + paymentIntentId));

        // Actualizar estado según el resultado de Stripe
        String status = paymentIntent.getStatus();

        if ("succeeded".equals(status)) {
            pago.setEstadoPago("PAGADO");
            pagoRepository.save(pago);
            return true;
        } else if ("requires_payment_method".equals(status) || "canceled".equals(status)) {
            pago.setEstadoPago("RECHAZADO");
            pagoRepository.save(pago);
            return false;
        }

        // Estado intermedio (processing, requires_action, etc.)
        return false;
    }

    /**
     * Verifica el estado de un pago en Stripe
     *
     * @param paymentIntentId ID del PaymentIntent
     * @return Estado del pago
     * @throws StripeException si hay error en Stripe
     */
    public String verificarEstadoPago(String paymentIntentId) throws StripeException {
        Stripe.apiKey = stripeSecretKey;
        PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);
        return paymentIntent.getStatus();
    }
}
