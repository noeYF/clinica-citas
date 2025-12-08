package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Cita;
import com.clinica.clinica_citas.model.Pago;
import com.clinica.clinica_citas.repository.CitaRepository;
import com.clinica.clinica_citas.repository.PagoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/paciente/citas")
public class HistorialCitasController {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private PagoRepository pagoRepository;

    /**
     * GET /paciente/citas
     * Muestra el historial completo de citas del paciente logueado
     */
    @GetMapping
    public String mostrarHistorialCitas(Authentication authentication, Model model, RedirectAttributes redirectAttrs) {
        try {
            // Obtener DNI del paciente autenticado
            String dniPaciente = authentication.getName();
            System.out.println("📋 Mostrando historial de citas para paciente: " + dniPaciente);

            // Buscar todas las citas del paciente
            List<Cita> todasLasCitas = citaRepository.findByNumeroDocumentoPaciente(dniPaciente);

            // Separar por estado
            List<Cita> citasPendientes = todasLasCitas.stream()
                    .filter(c -> "PENDIENTE".equals(c.getEstado()))
                    .sorted((c1, c2) -> {
                        int fechaComparison = c1.getFecha().compareTo(c2.getFecha());
                        return fechaComparison != 0 ? fechaComparison : c1.getHora().compareTo(c2.getHora());
                    })
                    .toList();

            List<Cita> citasAtendidas = todasLasCitas.stream()
                    .filter(c -> "ATENDIDA".equals(c.getEstado()))
                    .sorted((c1, c2) -> {
                        int fechaComparison = c2.getFecha().compareTo(c1.getFecha());
                        return fechaComparison != 0 ? fechaComparison : c2.getHora().compareTo(c1.getHora());
                    })
                    .toList();

            List<Cita> citasCanceladas = todasLasCitas.stream()
                    .filter(c -> "CANCELADA".equals(c.getEstado()))
                    .sorted((c1, c2) -> {
                        int fechaComparison = c2.getFecha().compareTo(c1.getFecha());
                        return fechaComparison != 0 ? fechaComparison : c2.getHora().compareTo(c1.getHora());
                    })
                    .toList();

            // Agregar atributos al modelo
            model.addAttribute("citasPendientes", citasPendientes);
            model.addAttribute("citasAtendidas", citasAtendidas);
            model.addAttribute("citasCanceladas", citasCanceladas);
            model.addAttribute("totalCitas", todasLasCitas.size());

            System.out.println("✅ Se encontraron " + todasLasCitas.size() + " citas en total");
            System.out.println("   - Pendientes: " + citasPendientes.size());
            System.out.println("   - Atendidas: " + citasAtendidas.size());
            System.out.println("   - Canceladas: " + citasCanceladas.size());

            return "paciente/historial-citas";

        } catch (Exception e) {
            System.err.println("❌ Error al cargar historial de citas: " + e.getMessage());
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al cargar el historial de citas");
            return "redirect:/bienvenido";
        }
    }

    /**
     * GET /paciente/citas/{id}
     * Muestra el detalle completo de una cita específica
     */
    @GetMapping("/{id}")
    public String mostrarResumenCita(
            @PathVariable Integer id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttrs) {
        try {
            // Obtener DNI del paciente autenticado
            String dniPaciente = authentication.getName();
            System.out.println("🔍 Buscando detalle de cita " + id + " para paciente: " + dniPaciente);

            // Buscar la cita
            Cita cita = citaRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

            // VALIDACIÓN DE SEGURIDAD: Verificar que la cita pertenece al paciente logueado
            if (!cita.getNumeroDocumentoPaciente().equals(dniPaciente)) {
                System.err.println("⚠️ ACCESO DENEGADO: El paciente " + dniPaciente +
                                 " intentó acceder a la cita " + id +
                                 " que pertenece a " + cita.getNumeroDocumentoPaciente());
                redirectAttrs.addFlashAttribute("error", "No tienes permiso para ver esta cita");
                return "redirect:/paciente/citas";
            }

            // Buscar información de pago asociada
            Pago pago = pagoRepository.findByIdCita(id).orElse(null);

            // Validaciones de null-safety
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

            String nombrePaciente = "Paciente no disponible";
            if (cita.getPaciente() != null && cita.getPaciente().getPersona() != null) {
                nombrePaciente = cita.getPaciente().getPersona().getNombre() + " " +
                               cita.getPaciente().getPersona().getApellido();
            }

            // Pasar datos al modelo
            model.addAttribute("cita", cita);
            model.addAttribute("pago", pago);
            model.addAttribute("nombreDoctor", nombreDoctor);
            model.addAttribute("especialidad", especialidad);
            model.addAttribute("nombrePaciente", nombrePaciente);

            System.out.println("✅ Detalle de cita cargado exitosamente");
            System.out.println("   - Estado: " + cita.getEstado());
            System.out.println("   - Doctor: " + nombreDoctor);
            System.out.println("   - Especialidad: " + especialidad);
            System.out.println("   - Pago: " + (pago != null ? "Sí (" + pago.getEstadoPago() + ")" : "No"));

            return "paciente/resumen-cita";

        } catch (Exception e) {
            System.err.println("❌ Error al cargar detalle de cita: " + e.getMessage());
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al cargar el detalle de la cita");
            return "redirect:/paciente/citas";
        }
    }
}
