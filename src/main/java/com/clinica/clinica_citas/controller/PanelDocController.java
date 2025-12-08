package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Cita;
import com.clinica.clinica_citas.model.Doctor;
import com.clinica.clinica_citas.model.HistoriaMedica;
import com.clinica.clinica_citas.model.Paciente;
import com.clinica.clinica_citas.repository.DoctorRepository;
import com.clinica.clinica_citas.repository.PacienteRepository;
import com.clinica.clinica_citas.service.CitaService;
import com.clinica.clinica_citas.service.HistoriaMedicaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/panelDoc")
public class PanelDocController {

    private final DoctorRepository doctorRepository;
    private final PacienteRepository pacienteRepository;
    private final CitaService citaService;
    private final HistoriaMedicaService historiaMedicaService;

    public PanelDocController(DoctorRepository doctorRepository,
                             PacienteRepository pacienteRepository,
                             CitaService citaService,
                             HistoriaMedicaService historiaMedicaService) {
        this.doctorRepository = doctorRepository;
        this.pacienteRepository = pacienteRepository;
        this.citaService = citaService;
        this.historiaMedicaService = historiaMedicaService;
    }

    /**
     * PANEL PRINCIPAL DEL DOCTOR - MUESTRA CITAS DEL DÍA
     */
    @GetMapping
    public String mostrarPanel(Authentication auth, Model model) {
        System.out.println("\n");
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║         🏥 PANEL DEL DOCTOR - INICIO                      ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");

        // 1. Obtener DNI del doctor autenticado y limpiarlo
        String numeroDocumentoDoctor = auth.getName();
        if (numeroDocumentoDoctor != null) {
            numeroDocumentoDoctor = numeroDocumentoDoctor.trim();
        }

        System.out.println("📋 DNI Doctor autenticado:");
        System.out.println("   Original: '" + auth.getName() + "'");
        System.out.println("   Limpio  : '" + numeroDocumentoDoctor + "'");
        System.out.println("   Longitud: " + numeroDocumentoDoctor.length() + " caracteres");

        // 2. Buscar doctor en base de datos
        Doctor doctor = doctorRepository.findById(numeroDocumentoDoctor).orElse(null);

        if (doctor == null) {
            System.out.println("❌ ERROR: Doctor NO encontrado en BD");
            System.out.println("   Redirigiendo a /login");
            System.out.println("╚════════════════════════════════════════════════════════════╝\n");
            return "redirect:/login";
        }

        if (doctor.getPersona() == null) {
            System.out.println("❌ ERROR: Doctor encontrado pero sin datos de Persona");
            System.out.println("   Redirigiendo a /login");
            System.out.println("╚════════════════════════════════════════════════════════════╝\n");
            return "redirect:/login";
        }

        System.out.println("✅ Doctor encontrado:");
        System.out.println("   Nombre completo: " + doctor.getPersona().getNombre() + " " + doctor.getPersona().getApellido());
        System.out.println("   Especialidad ID: " + doctor.getIdEspecialidad());

        // 3. Crear nombre completo para mostrar
        String nombreCompleto = "Dr. " + doctor.getPersona().getNombre() + " " + doctor.getPersona().getApellido();
        model.addAttribute("nombreDoctor", nombreCompleto);
        System.out.println("   Nombre en modelo: " + nombreCompleto);

        // 4. Obtener fecha de hoy
        LocalDate hoy = LocalDate.now();
        System.out.println("📅 Fecha de hoy: " + hoy);

        // 5. Obtener citas del día (el servicio tiene logging interno)
        List<Cita> citasDelDia = citaService.obtenerCitasDelDoctorPorFecha(numeroDocumentoDoctor, hoy);

        // 6. Procesar resultados
        int totalCitas = (citasDelDia != null) ? citasDelDia.size() : 0;

        System.out.println("\n📊 RESUMEN:");
        System.out.println("   Total citas encontradas: " + totalCitas);

        if (citasDelDia != null && !citasDelDia.isEmpty()) {
            System.out.println("   ✅ Enviando " + totalCitas + " citas al modelo HTML");
            System.out.println("\n   📋 Detalle de citas:");

            for (int i = 0; i < citasDelDia.size(); i++) {
                Cita cita = citasDelDia.get(i);
                String nombrePaciente = "Sin datos";

                if (cita.getPaciente() != null && cita.getPaciente().getPersona() != null) {
                    nombrePaciente = cita.getPaciente().getPersona().getNombre() + " " +
                                   cita.getPaciente().getPersona().getApellido();
                }

                System.out.println("   " + (i + 1) + ". Cita ID: " + cita.getIdCita());
                System.out.println("      └─ Paciente: " + nombrePaciente + " (DNI: " + cita.getNumeroDocumentoPaciente() + ")");
                System.out.println("      └─ Hora: " + cita.getHora());
                System.out.println("      └─ Estado: " + cita.getEstado());
            }
        } else {
            System.out.println("   ⚠️ No hay citas para hoy - se mostrará mensaje vacío");
        }

        // 7. Agregar atributos al modelo
        model.addAttribute("citas", citasDelDia != null ? citasDelDia : List.of());
        model.addAttribute("fechaHoy", hoy);

        System.out.println("\n✅ Modelo preparado correctamente:");
        System.out.println("   - nombreDoctor: " + nombreCompleto);
        System.out.println("   - citas: " + totalCitas + " elementos");
        System.out.println("   - fechaHoy: " + hoy);

        System.out.println("\n🎨 Renderizando vista: panelDoc/index");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");

        return "panelDoc/index";
    }

    /**
     * CAMBIAR ESTADO DE UNA CITA (AJAX)
     */
    @PostMapping("/cambiar-estado-cita")
    @ResponseBody
    public ResponseEntity<?> cambiarEstadoCita(@RequestParam Integer idCita,
                                               @RequestParam String nuevoEstado) {
        try {
            System.out.println("\n🔄 POST /panelDoc/cambiar-estado-cita");
            System.out.println("   ID Cita: " + idCita);
            System.out.println("   Nuevo estado: " + nuevoEstado);

            citaService.cambiarEstadoCita(idCita, nuevoEstado);

            System.out.println("   ✅ Estado cambiado exitosamente\n");
            return ResponseEntity.ok(new MensajeRespuesta("Estado actualizado correctamente", true));

        } catch (Exception e) {
            System.out.println("   ❌ Error: " + e.getMessage() + "\n");
            return ResponseEntity.badRequest().body(new MensajeRespuesta(e.getMessage(), false));
        }
    }

    /**
     * OBTENER HISTORIAL MÉDICO DE UN PACIENTE (AJAX)
     */
    @GetMapping("/historial-paciente/{numeroDocumentoPaciente}")
    @ResponseBody
    public ResponseEntity<?> obtenerHistorialPaciente(@PathVariable String numeroDocumentoPaciente) {
        try {
            System.out.println("\n🔍 GET /panelDoc/historial-paciente/" + numeroDocumentoPaciente);

            // Obtener paciente
            Paciente paciente = pacienteRepository.findById(numeroDocumentoPaciente).orElse(null);

            if (paciente == null) {
                System.out.println("   ❌ Paciente no encontrado\n");
                return ResponseEntity.badRequest()
                        .body(new MensajeRespuesta("Paciente no encontrado", false));
            }

            System.out.println("   ✅ Paciente encontrado: " +
                    (paciente.getPersona() != null ?
                            paciente.getPersona().getNombre() + " " + paciente.getPersona().getApellido() :
                            "Sin nombre"));

            // Obtener historial médico
            List<HistoriaMedica> historial = historiaMedicaService
                    .obtenerHistorialOrdenadoPorFecha(numeroDocumentoPaciente);

            System.out.println("   📋 Historial: " + (historial != null ? historial.size() : 0) + " registros");

            // Crear respuesta con paciente e historial
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("paciente", paciente);
            respuesta.put("historial", historial != null ? historial : List.of());

            System.out.println("   ✅ Respuesta enviada correctamente\n");
            return ResponseEntity.ok(respuesta);

        } catch (Exception e) {
            System.out.println("   ❌ Error: " + e.getMessage() + "\n");
            return ResponseEntity.badRequest()
                    .body(new MensajeRespuesta("Error al obtener historial: " + e.getMessage(), false));
        }
    }

    /**
     * Clase interna para respuestas JSON
     */
    static class MensajeRespuesta {
        private final String mensaje;
        private final boolean exito;

        public MensajeRespuesta(String mensaje, boolean exito) {
            this.mensaje = mensaje;
            this.exito = exito;
        }

        public String getMensaje() {
            return mensaje;
        }

        public boolean isExito() {
            return exito;
        }
    }
}

