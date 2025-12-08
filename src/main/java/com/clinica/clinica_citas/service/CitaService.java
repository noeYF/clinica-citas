package com.clinica.clinica_citas.service;

import com.clinica.clinica_citas.model.Cita;
import com.clinica.clinica_citas.model.Pago;
import com.clinica.clinica_citas.repository.CitaRepository;
import com.clinica.clinica_citas.repository.PagoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final PagoRepository pagoRepository;

    public CitaService(CitaRepository citaRepository, PagoRepository pagoRepository) {
        this.citaRepository = citaRepository;
        this.pagoRepository = pagoRepository;
    }

    /**
     * Validar datos de la cita antes de crearla
     */
    public Map<String, String> validarCita(String numeroDocumentoPaciente,
                                           String numeroDocumentoDoctor,
                                           LocalDate fecha,
                                           LocalTime hora) {
        Map<String, String> errores = new HashMap<>();

        // Validar que la fecha no sea pasada
        if (fecha.isBefore(LocalDate.now())) {
            errores.put("fecha", "La fecha de la cita no puede ser anterior a hoy");
        }

        // Validar que el doctor no tenga otra cita a esa hora
        boolean doctorOcupado = citaRepository.existsByNumeroDocumentoDoctorAndFechaAndHora(
                numeroDocumentoDoctor, fecha, hora);

        if (doctorOcupado) {
            errores.put("horario", "El doctor ya tiene una cita programada en ese horario");
        }

        // Validar que el paciente no tenga otra cita a esa hora
        boolean pacienteOcupado = citaRepository.existsByNumeroDocumentoPacienteAndFechaAndHora(
                numeroDocumentoPaciente, fecha, hora);

        if (pacienteOcupado) {
            errores.put("horario", "Ya tienes una cita programada en ese horario");
        }

        return errores;
    }

    /**
     * Crear cita SIN pago - El pago se realizará después mediante Stripe o MercadoPago
     */
    @Transactional
    public Cita crearCitaSinPago(String numeroDocumentoPaciente,
                                 String numeroDocumentoDoctor,
                                 LocalDate fecha,
                                 LocalTime hora) throws Exception {

        // Validar datos
        Map<String, String> errores = validarCita(numeroDocumentoPaciente, numeroDocumentoDoctor, fecha, hora);
        if (!errores.isEmpty()) {
            String mensajeError = String.join(". ", errores.values());
            throw new Exception(mensajeError);
        }

        try {
            // Crear la cita
            Cita cita = new Cita();
            cita.setNumeroDocumentoPaciente(numeroDocumentoPaciente);
            cita.setNumeroDocumentoDoctor(numeroDocumentoDoctor);
            cita.setFecha(fecha);
            cita.setHora(hora);
            cita.setEstado("PENDIENTE");

            cita = citaRepository.save(cita);

            System.out.println("✅ Cita creada exitosamente. ID: " + cita.getIdCita());
            System.out.println("   Paciente: " + numeroDocumentoPaciente);
            System.out.println("   Doctor: " + numeroDocumentoDoctor);
            System.out.println("   Fecha: " + fecha + " | Hora: " + hora);
            System.out.println("   Estado: PENDIENTE (esperando pago)");

            return cita;

        } catch (Exception e) {
            throw new Exception("Error al crear la cita: " + e.getMessage());
        }
    }

    /**
     * Crear cita y registrar pago en una transacción
     */
    @Transactional
    public Cita crearCitaConPago(String numeroDocumentoPaciente,
                                 String numeroDocumentoDoctor,
                                 LocalDate fecha,
                                 LocalTime hora,
                                 String metodoPago) throws Exception {

        // Validar datos
        Map<String, String> errores = validarCita(numeroDocumentoPaciente, numeroDocumentoDoctor, fecha, hora);
        if (!errores.isEmpty()) {
            String mensajeError = String.join(". ", errores.values());
            throw new Exception(mensajeError);
        }

        try {
            // Crear la cita
            Cita cita = new Cita();
            cita.setNumeroDocumentoPaciente(numeroDocumentoPaciente);
            cita.setNumeroDocumentoDoctor(numeroDocumentoDoctor);
            cita.setFecha(fecha);
            cita.setHora(hora);
            cita.setEstado("PENDIENTE");

            cita = citaRepository.save(cita);

            // Crear el pago
            Pago pago = new Pago();
            pago.setIdCita(cita.getIdCita());
            pago.setMonto(new BigDecimal("40.00")); // Monto fijo de S/ 40.00
            pago.setFecha(LocalDate.now());
            pago.setMetodoPago(metodoPago);
            pago.setEstadoPago("PAGADO");

            pagoRepository.save(pago);

            return cita;

        } catch (Exception e) {
            throw new Exception("Error al crear la cita: " + e.getMessage());
        }
    }

    /**
     * MÉTODO PRINCIPAL: Obtener citas del doctor para una fecha específica
     * ESTRATEGIA DE FALLBACK MÚLTIPLE para garantizar que funcione
     */
    public List<Cita> obtenerCitasDelDoctorPorFecha(String numeroDocumentoDoctor, LocalDate fecha) {
        // Limpiar DNI de espacios
        String dniLimpio = numeroDocumentoDoctor != null ? numeroDocumentoDoctor.trim() : "";

        System.out.println("════════════════════════════════════════");
        System.out.println("🔍 CitaService.obtenerCitasDelDoctorPorFecha");
        System.out.println("   DNI recibido: '" + numeroDocumentoDoctor + "'");
        System.out.println("   DNI limpio: '" + dniLimpio + "'");
        System.out.println("   Fecha: " + fecha);

        List<Cita> citas = null;

        // INTENTO 1: Query nativa con TRIM
        try {
            System.out.println("   📌 Intento 1: Query nativa con TRIM");
            citas = citaRepository.buscarCitasPorDoctorYFechaNative(dniLimpio, fecha);
            if (citas != null && !citas.isEmpty()) {
                System.out.println("   ✅ Éxito con query nativa. Encontradas: " + citas.size());
                System.out.println("════════════════════════════════════════");
                return citas;
            }
            System.out.println("   ⚠️ Query nativa devolvió vacío");
        } catch (Exception e) {
            System.out.println("   ❌ Error en query nativa: " + e.getMessage());
        }

        // INTENTO 2: Query JPQL con TRIM
        try {
            System.out.println("   📌 Intento 2: Query JPQL con TRIM");
            citas = citaRepository.buscarCitasPorDoctorYFechaJPQL(dniLimpio, fecha);
            if (citas != null && !citas.isEmpty()) {
                System.out.println("   ✅ Éxito con query JPQL. Encontradas: " + citas.size());
                System.out.println("════════════════════════════════════════");
                return citas;
            }
            System.out.println("   ⚠️ Query JPQL devolvió vacío");
        } catch (Exception e) {
            System.out.println("   ❌ Error en query JPQL: " + e.getMessage());
        }

        // INTENTO 3: Query simple sin TRIM
        try {
            System.out.println("   📌 Intento 3: Query simple sin TRIM");
            citas = citaRepository.buscarCitasSimple(dniLimpio, fecha);
            if (citas != null && !citas.isEmpty()) {
                System.out.println("   ✅ Éxito con query simple. Encontradas: " + citas.size());
                System.out.println("════════════════════════════════════════");
                return citas;
            }
            System.out.println("   ⚠️ Query simple devolvió vacío");
        } catch (Exception e) {
            System.out.println("   ❌ Error en query simple: " + e.getMessage());
        }

        // INTENTO 4: Método Spring Data JPA convencional
        try {
            System.out.println("   📌 Intento 4: Método Spring Data convencional");
            citas = citaRepository.findByNumeroDocumentoDoctorAndFecha(dniLimpio, fecha);
            if (citas != null && !citas.isEmpty()) {
                System.out.println("   ✅ Éxito con método convencional. Encontradas: " + citas.size());
                System.out.println("════════════════════════════════════════");
                return citas;
            }
            System.out.println("   ⚠️ Método convencional devolvió vacío");
        } catch (Exception e) {
            System.out.println("   ❌ Error en método convencional: " + e.getMessage());
        }

        // INTENTO 5: Buscar todas las citas del doctor y filtrar en Java
        try {
            System.out.println("   📌 Intento 5: Buscar todas y filtrar en Java");
            List<Cita> todasLasCitas = citaRepository.findByNumeroDocumentoDoctor(dniLimpio);
            System.out.println("   📋 Total citas del doctor: " + (todasLasCitas != null ? todasLasCitas.size() : "null"));

            if (todasLasCitas != null && !todasLasCitas.isEmpty()) {
                citas = todasLasCitas.stream()
                        .filter(c -> c.getFecha() != null && c.getFecha().equals(fecha))
                        .sorted((c1, c2) -> c1.getHora().compareTo(c2.getHora()))
                        .toList();

                System.out.println("   📅 Citas filtradas por fecha " + fecha + ": " + citas.size());

                if (!citas.isEmpty()) {
                    System.out.println("   ✅ Éxito filtrando en Java. Encontradas: " + citas.size());
                    System.out.println("════════════════════════════════════════");
                    return citas;
                }
            }
        } catch (Exception e) {
            System.out.println("   ❌ Error filtrando en Java: " + e.getMessage());
        }

        // INTENTO 6: Buscar con LIKE (para encontrar DNI con espacios o caracteres extra)
        try {
            System.out.println("   📌 Intento 6: Query con LIKE (busca DNI que contenga el valor)");
            citas = citaRepository.buscarCitasConLike(dniLimpio, fecha);
            if (citas != null && !citas.isEmpty()) {
                System.out.println("   ✅ Éxito con LIKE. Encontradas: " + citas.size());
                System.out.println("   ⚠️ ADVERTENCIA: El DNI en BD tiene caracteres extra o espacios");

                // Mostrar DNI real en BD
                for (Cita c : citas) {
                    System.out.println("   📋 DNI en BD: '" + c.getNumeroDocumentoDoctor() + "' (length: " +
                                     c.getNumeroDocumentoDoctor().length() + ")");
                }

                System.out.println("════════════════════════════════════════");
                return citas;
            }
            System.out.println("   ⚠️ Query LIKE devolvió vacío");
        } catch (Exception e) {
            System.out.println("   ❌ Error en query LIKE: " + e.getMessage());
        }

        // INTENTO 7: Buscar TODAS las citas de esa fecha y filtrar en Java por DNI con LIKE
        try {
            System.out.println("   📌 Intento 7: Buscar TODAS las citas de la fecha y filtrar en Java");
            List<Cita> todasLasCitasFecha = citaRepository.buscarTodasPorFecha(fecha);
            System.out.println("   📋 Total citas en la fecha: " + (todasLasCitasFecha != null ? todasLasCitasFecha.size() : "null"));

            if (todasLasCitasFecha != null && !todasLasCitasFecha.isEmpty()) {
                // Mostrar todas las citas para debugging
                System.out.println("   📋 Citas existentes en la fecha:");
                for (Cita c : todasLasCitasFecha) {
                    System.out.println("      - DNI Doctor: '" + c.getNumeroDocumentoDoctor() + "' | " +
                                     "Paciente: " + c.getNumeroDocumentoPaciente() + " | " +
                                     "Hora: " + c.getHora());
                }

                // Filtrar por DNI con contains
                citas = todasLasCitasFecha.stream()
                        .filter(c -> c.getNumeroDocumentoDoctor() != null &&
                                   c.getNumeroDocumentoDoctor().contains(dniLimpio))
                        .sorted((c1, c2) -> c1.getHora().compareTo(c2.getHora()))
                        .toList();

                System.out.println("   📅 Citas filtradas con contains('" + dniLimpio + "'): " + citas.size());

                if (!citas.isEmpty()) {
                    System.out.println("   ✅ Éxito filtrando con contains. Encontradas: " + citas.size());
                    System.out.println("   ⚠️ ADVERTENCIA: El DNI real en BD es diferente:");
                    for (Cita c : citas) {
                        System.out.println("      DNI en BD: '" + c.getNumeroDocumentoDoctor() + "'");
                        System.out.println("      DNI buscado: '" + dniLimpio + "'");
                    }
                    System.out.println("════════════════════════════════════════");
                    return citas;
                }
            }
        } catch (Exception e) {
            System.out.println("   ❌ Error filtrando todas las citas: " + e.getMessage());
        }

        System.out.println("   ❌ NINGÚN MÉTODO FUNCIONÓ - Devolviendo lista vacía");
        System.out.println("   💡 SUGERENCIA: Ejecutar en PostgreSQL:");
        System.out.println("   SELECT * FROM cita WHERE TRIM(numero_documento_doctor) = '" + dniLimpio + "' AND fecha = '" + fecha + "';");
        System.out.println("════════════════════════════════════════");

        return List.of(); // Lista vacía en lugar de null
    }

    /**
     * Cambiar el estado de una cita
     */
    @Transactional
    public void cambiarEstadoCita(Integer idCita, String nuevoEstado) throws Exception {
        System.out.println("🔄 Cambiando estado de cita " + idCita + " a " + nuevoEstado);

        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new Exception("Cita no encontrada con ID: " + idCita));

        // Validar que el estado sea válido
        if (!nuevoEstado.matches("^(PENDIENTE|ATENDIDA|CANCELADA)$")) {
            throw new Exception("Estado inválido. Debe ser PENDIENTE, ATENDIDA o CANCELADA");
        }

        String estadoAnterior = cita.getEstado();
        cita.setEstado(nuevoEstado);
        citaRepository.save(cita);

        System.out.println("✅ Estado cambiado exitosamente: " + estadoAnterior + " → " + nuevoEstado);
    }
}
