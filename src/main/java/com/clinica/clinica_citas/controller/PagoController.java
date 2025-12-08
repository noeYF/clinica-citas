package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.service.MercadoPagoService;
import com.clinica.clinica_citas.service.StripeService;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/pago")
public class PagoController {

    @Autowired
    private StripeService stripeService;

    @Autowired
    private MercadoPagoService mercadoPagoService;

    @Autowired
    private com.clinica.clinica_citas.service.PagoEfectivoSimuladoService pagoEfectivoSimuladoService;

    @Autowired
    private com.clinica.clinica_citas.repository.CitaRepository citaRepository;

    // ==================== STRIPE - PAGO CON TARJETA ====================

    /**
     * Muestra la página de selección de método de pago
     */
    @GetMapping("/seleccionar/{idCita}")
    public String seleccionarMetodoPago(@PathVariable Integer idCita, Model model) {
        // Monto fijo para consultas médicas: S/ 40.00
        model.addAttribute("idCita", idCita);
        model.addAttribute("monto", "40.00");
        return "pago/seleccionar-metodo";
    }

    /**
     * Muestra el formulario de pago con tarjeta
     */
    @GetMapping("/tarjeta/{idCita}")
    public String mostrarFormularioTarjeta(@PathVariable Integer idCita, Model model) {
        // Monto fijo para consultas médicas: S/ 40.00
        model.addAttribute("idCita", idCita);
        model.addAttribute("monto", "40.00");
        return "pago/pago-tarjeta";
    }

    /**
     * Crea un PaymentIntent de Stripe
     * Endpoint llamado desde JavaScript en el frontend
     */
    @PostMapping("/tarjeta/crear-intent")
    @ResponseBody
    public ResponseEntity<Map<String, String>> crearPaymentIntent(@RequestBody Map<String, Object> data) {
        try {
            Integer idCita = Integer.parseInt(data.get("idCita").toString());
            BigDecimal monto = new BigDecimal(data.get("monto").toString());

            Map<String, String> result = stripeService.crearPaymentIntent(idCita, monto);

            return ResponseEntity.ok(result);

        } catch (StripeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al crear PaymentIntent: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);

        } catch (IllegalStateException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error inesperado: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Confirma el pago con tarjeta
     * Endpoint llamado desde JavaScript después de que Stripe procesa el pago
     */
    @PostMapping("/tarjeta/confirmar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> confirmarPagoTarjeta(@RequestBody Map<String, String> data) {
        try {
            String paymentIntentId = data.get("paymentIntentId");

            boolean exitoso = stripeService.confirmarPago(paymentIntentId);

            Map<String, Object> response = new HashMap<>();
            response.put("exitoso", exitoso);
            response.put("mensaje", exitoso ? "Pago confirmado exitosamente" : "El pago no pudo ser procesado");

            return ResponseEntity.ok(response);

        } catch (StripeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("exitoso", false);
            error.put("mensaje", "Error al confirmar pago: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("exitoso", false);
            error.put("mensaje", "Error inesperado: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // ==================== PAGOEFECTIVO SIMULADO ====================

    /**
     * Muestra la página de simulación de PagoEfectivo
     * Permite al usuario elegir entre simular pago exitoso o rechazado
     */
    @GetMapping("/efectivo/{idCita}")
    public String mostrarPagoEfectivoSimulado(@PathVariable Integer idCita, Model model) {
        System.out.println("🟦 Mostrando página de simulación PagoEfectivo - ID Cita: " + idCita);

        // Monto fijo para consultas médicas: S/ 40.00
        model.addAttribute("idCita", idCita);
        model.addAttribute("monto", "40.00");

        return "pago/pago-efectivo-simulado";
    }

    /**
     * Simula un pago exitoso con PagoEfectivo
     */
    @PostMapping("/efectivo/simular-exito")
    public String simularPagoExitoso(@RequestParam Integer idCita,
                                     @RequestParam BigDecimal monto,
                                     Model model) {
        System.out.println("🟢 Simulando pago exitoso - ID Cita: " + idCita);

        try {
            System.out.println("🟢 [DEBUG] Monto recibido: " + monto);

            // Obtener información completa de la cita
            com.clinica.clinica_citas.model.Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con ID: " + idCita));

            System.out.println("🟢 [DEBUG] Cita encontrada: " + cita.getIdCita());

            // Obtener información del doctor y especialidad con null-safety
            String nombreDoctor = "Doctor no disponible";
            String especialidad = "Especialidad no disponible";

            if (cita.getDoctor() != null) {
                if (cita.getDoctor().getPersona() != null) {
                    nombreDoctor = cita.getDoctor().getPersona().getNombre() + " " +
                                 cita.getDoctor().getPersona().getApellido();
                }
                if (cita.getDoctor().getEspecialidad() != null) {
                    especialidad = cita.getDoctor().getEspecialidad().getNombreEspecialidad();
                }
            }

            System.out.println("🟢 [DEBUG] Doctor: " + nombreDoctor + ", Especialidad: " + especialidad);

            // Crear pago simulado en la BD
            com.clinica.clinica_citas.model.Pago pago = pagoEfectivoSimuladoService.simularPagoExitoso(idCita, monto);

            // Pasar datos al template
            model.addAttribute("cip", pago.getTransactionId());
            model.addAttribute("monto", pago.getMonto());
            model.addAttribute("fecha", pago.getFecha());
            model.addAttribute("fechaActual", java.time.LocalDate.now());
            model.addAttribute("idCita", idCita);
            model.addAttribute("nombreDoctor", nombreDoctor);
            model.addAttribute("especialidad", especialidad);
            model.addAttribute("fechaCita", cita.getFecha());
            model.addAttribute("horaCita", cita.getHora());

            System.out.println("✅ [DEBUG] Pago exitoso completado, retornando vista");
            return "pago/simulacion-pago-exitoso";

        } catch (Exception e) {
            System.err.println("❌ ERROR en simularPagoExitoso: " + e.getClass().getName());
            System.err.println("❌ Mensaje: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error al procesar el pago: " + e.getMessage());
            return "error/500";
        }
    }

    /**
     * Simula un pago rechazado con PagoEfectivo
     */
    @PostMapping("/efectivo/simular-fallo")
    public String simularPagoRechazado(@RequestParam Integer idCita,
                                      @RequestParam BigDecimal monto,
                                      Model model) {
        System.out.println("🔴 Simulando pago rechazado - ID Cita: " + idCita);

        try {
            System.out.println("🔴 [DEBUG] Monto recibido: " + monto);

            // Obtener información completa de la cita
            com.clinica.clinica_citas.model.Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con ID: " + idCita));

            System.out.println("🔴 [DEBUG] Cita encontrada: " + cita.getIdCita());

            // Obtener información del doctor y especialidad con null-safety
            String nombreDoctor = "Doctor no disponible";
            String especialidad = "Especialidad no disponible";

            if (cita.getDoctor() != null) {
                if (cita.getDoctor().getPersona() != null) {
                    nombreDoctor = cita.getDoctor().getPersona().getNombre() + " " +
                                 cita.getDoctor().getPersona().getApellido();
                }
                if (cita.getDoctor().getEspecialidad() != null) {
                    especialidad = cita.getDoctor().getEspecialidad().getNombreEspecialidad();
                }
            }

            System.out.println("🔴 [DEBUG] Doctor: " + nombreDoctor + ", Especialidad: " + especialidad);

            // Crear pago simulado con estado RECHAZADO
            com.clinica.clinica_citas.model.Pago pago = pagoEfectivoSimuladoService.simularPagoRechazado(idCita, monto);

            // Pasar datos al template
            model.addAttribute("cip", pago.getTransactionId());
            model.addAttribute("monto", pago.getMonto());
            model.addAttribute("fecha", pago.getFecha());
            model.addAttribute("fechaActual", java.time.LocalDate.now());
            model.addAttribute("idCita", idCita);
            model.addAttribute("nombreDoctor", nombreDoctor);
            model.addAttribute("especialidad", especialidad);
            model.addAttribute("fechaCita", cita.getFecha());
            model.addAttribute("horaCita", cita.getHora());

            System.out.println("✅ [DEBUG] Pago rechazado completado, retornando vista");
            return "pago/simulacion-pago-fallido";

        } catch (Exception e) {
            System.err.println("❌ ERROR en simularPagoRechazado: " + e.getClass().getName());
            System.err.println("❌ Mensaje: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error al procesar el pago: " + e.getMessage());
            return "error/500";
        }
    }

    /**
     * Genera el ticket de PagoEfectivo con MercadoPago
     */
    @PostMapping("/efectivo/generar")
    @ResponseBody
    public ResponseEntity<Map<String, String>> generarTicketPagoEfectivo(@RequestBody Map<String, Object> data) {
        System.out.println("🔵 PagoController - POST /pago/efectivo/generar");
        System.out.println("   Request data: " + data);

        try {
            Integer idCita = Integer.parseInt(data.get("idCita").toString());
            BigDecimal monto = new BigDecimal(data.get("monto").toString());

            System.out.println("   Parsed - ID Cita: " + idCita + ", Monto: " + monto);

            Map<String, String> result = mercadoPagoService.generarTicketPagoEfectivo(idCita, monto);

            System.out.println("✅ Ticket generado exitosamente - Response: " + result);
            return ResponseEntity.ok(result);

        } catch (MPApiException e) {
            System.out.println("🔴 MPApiException en controlador:");
            System.out.println("   Status: " + e.getStatusCode());
            System.out.println("   Message: " + e.getMessage());
            if (e.getApiResponse() != null) {
                System.out.println("   API Response Content: " + e.getApiResponse().getContent());
            }

            Map<String, String> error = new HashMap<>();
            error.put("error", "Error de API de MercadoPago: " + e.getMessage());
            if (e.getApiResponse() != null && e.getApiResponse().getContent() != null) {
                error.put("details", e.getApiResponse().getContent());
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);

        } catch (MPException e) {
            System.out.println("🔴 MPException en controlador:");
            System.out.println("   Message: " + e.getMessage());
            System.out.println("   Cause: " + (e.getCause() != null ? e.getCause().getMessage() : "null"));
            e.printStackTrace();

            Map<String, String> error = new HashMap<>();
            error.put("error", "Error de MercadoPago: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);

        } catch (IllegalStateException e) {
            System.out.println("⚠️ IllegalStateException: " + e.getMessage());

            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

        } catch (Exception e) {
            System.out.println("🔴 Error inesperado en controlador:");
            System.out.println("   Class: " + e.getClass().getName());
            System.out.println("   Message: " + e.getMessage());
            e.printStackTrace();

            Map<String, String> error = new HashMap<>();
            error.put("error", "Error inesperado: " + e.getMessage());
            error.put("type", e.getClass().getSimpleName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Consulta el estado de un pago en efectivo
     */
    @GetMapping("/efectivo/estado/{idCita}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> consultarEstadoPagoEfectivo(@PathVariable Integer idCita) {
        try {
            Map<String, Object> info = mercadoPagoService.obtenerInfoPago(idCita);
            return ResponseEntity.ok(info);

        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Error al consultar estado: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Página de éxito después del pago
     */
    @GetMapping("/efectivo/exito")
    public String pagoEfectivoExito() {
        return "pago/pago-exito";
    }

    /**
     * Página de error después del pago
     */
    @GetMapping("/efectivo/error")
    public String pagoEfectivoError() {
        return "pago/pago-error";
    }

    /**
     * Página de pago pendiente
     */
    @GetMapping("/efectivo/pendiente")
    public String pagoEfectivoPendiente() {
        return "pago/pago-pendiente";
    }
}
