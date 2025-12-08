package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Cita;
import com.clinica.clinica_citas.model.HistoriaMedica;
import com.clinica.clinica_citas.repository.CitaRepository;
import com.clinica.clinica_citas.repository.HistoriaMedicaRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/doctor/citas")
public class DoctorCitasController {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private HistoriaMedicaRepository historiaMedicaRepository;

    /**
     * GET /doctor/citas
     * Muestra el historial completo de citas del doctor
     */
    @GetMapping
    public String mostrarHistorialCitas(Authentication authentication, Model model, RedirectAttributes redirectAttrs) {
        try {
            // Obtener DNI del doctor autenticado
            String dniDoctor = authentication.getName();
            System.out.println("📋 Mostrando historial de citas para doctor: " + dniDoctor);

            // Buscar todas las citas del doctor
            List<Cita> todasLasCitas = citaRepository.findByNumeroDocumentoDoctor(dniDoctor);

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

            return "doctor/historial-citas";

        } catch (Exception e) {
            System.err.println("❌ Error al cargar historial de citas: " + e.getMessage());
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al cargar el historial de citas");
            return "redirect:/panelDoc";
        }
    }

    /**
     * GET /doctor/citas/{id}
     * Muestra el formulario para modificar una cita atendida
     */
    @GetMapping("/{id}")
    public String mostrarFormularioModificar(
            @PathVariable Integer id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttrs) {
        try {
            // Obtener DNI del doctor autenticado
            String dniDoctor = authentication.getName();
            System.out.println("📝 Doctor " + dniDoctor + " accediendo a modificar cita #" + id);

            // Buscar la cita
            Cita cita = citaRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

            // VALIDACIÓN DE SEGURIDAD: Verificar que la cita pertenece al doctor logueado
            if (!cita.getNumeroDocumentoDoctor().equals(dniDoctor)) {
                System.err.println("⚠️ ACCESO DENEGADO: El doctor " + dniDoctor +
                                 " intentó modificar la cita " + id +
                                 " que pertenece al doctor " + cita.getNumeroDocumentoDoctor());
                redirectAttrs.addFlashAttribute("error", "No tienes permiso para modificar esta cita");
                return "redirect:/panelDoc";
            }

            // Validaciones de null-safety
            String nombrePaciente = "Paciente no disponible";
            if (cita.getPaciente() != null && cita.getPaciente().getPersona() != null) {
                nombrePaciente = cita.getPaciente().getPersona().getNombre() + " " +
                               cita.getPaciente().getPersona().getApellido();
            }

            String especialidad = "Especialidad no disponible";
            if (cita.getDoctor() != null && cita.getDoctor().getEspecialidad() != null) {
                especialidad = cita.getDoctor().getEspecialidad().getNombreEspecialidad();
            }

            // Buscar historia médica existente para esta cita (si existe)
            // Nota: Buscamos por paciente, doctor y fecha
            HistoriaMedica historiaExistente = historiaMedicaRepository
                    .findByNumeroDocumentoPaciente(cita.getNumeroDocumentoPaciente())
                    .stream()
                    .filter(h -> h.getNumeroDocumentoDoctor().equals(dniDoctor) &&
                               h.getFecha().equals(cita.getFecha()))
                    .findFirst()
                    .orElse(null);

            // Pasar datos al modelo
            model.addAttribute("cita", cita);
            model.addAttribute("nombrePaciente", nombrePaciente);
            model.addAttribute("especialidad", especialidad);
            model.addAttribute("historiaExistente", historiaExistente);

            System.out.println("✅ Formulario de modificación cargado");
            System.out.println("   - Paciente: " + nombrePaciente);
            System.out.println("   - Especialidad: " + especialidad);
            System.out.println("   - Historia médica existente: " + (historiaExistente != null ? "Sí" : "No"));

            return "doctor/modificar-cita";

        } catch (Exception e) {
            System.err.println("❌ Error al cargar formulario de modificación: " + e.getMessage());
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al cargar la información de la cita");
            return "redirect:/panelDoc";
        }
    }

    /**
     * POST /doctor/citas/{id}/modificar
     * Procesa la modificación de una cita
     */
    @PostMapping("/{id}/modificar")
    @Transactional
    public String procesarModificacion(
            @PathVariable Integer id,
            Authentication authentication,
            @RequestParam String fecha,
            @RequestParam String diagnostico,
            @RequestParam(required = false) String tratamiento,
            @RequestParam(required = false) String observaciones,
            RedirectAttributes redirectAttrs) {
        try {
            // Obtener DNI del doctor autenticado
            String dniDoctor = authentication.getName();
            System.out.println("🔄 Procesando modificación de cita #" + id + " por doctor " + dniDoctor);

            // Validaciones básicas
            if (StringUtils.isBlank(fecha) || StringUtils.isBlank(diagnostico)) {
                redirectAttrs.addFlashAttribute("error", "La fecha y el diagnóstico son obligatorios");
                return "redirect:/doctor/citas/" + id;
            }

            diagnostico = diagnostico.trim();
            if (diagnostico.length() < 5 || diagnostico.length() > 500) {
                redirectAttrs.addFlashAttribute("error", "El diagnóstico debe tener entre 5 y 500 caracteres");
                return "redirect:/doctor/citas/" + id;
            }

            // Validar tratamiento si se proporciona
            if (StringUtils.isNotBlank(tratamiento)) {
                tratamiento = tratamiento.trim();
                if (tratamiento.length() > 500) {
                    redirectAttrs.addFlashAttribute("error", "El tratamiento no puede exceder 500 caracteres");
                    return "redirect:/doctor/citas/" + id;
                }
            }

            // Validar observaciones si se proporciona
            if (StringUtils.isNotBlank(observaciones)) {
                observaciones = observaciones.trim();
                if (observaciones.length() > 500) {
                    redirectAttrs.addFlashAttribute("error", "Las observaciones no pueden exceder 500 caracteres");
                    return "redirect:/doctor/citas/" + id;
                }
            }

            // Buscar la cita
            Cita cita = citaRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

            // VALIDACIÓN DE SEGURIDAD: Verificar que la cita pertenece al doctor logueado
            if (!cita.getNumeroDocumentoDoctor().equals(dniDoctor)) {
                System.err.println("⚠️ ACCESO DENEGADO en POST: El doctor " + dniDoctor +
                                 " intentó modificar la cita " + id);
                redirectAttrs.addFlashAttribute("error", "No tienes permiso para modificar esta cita");
                return "redirect:/panelDoc";
            }

            // Parsear y validar la nueva fecha
            LocalDate nuevaFecha;
            try {
                nuevaFecha = LocalDate.parse(fecha);
            } catch (Exception e) {
                redirectAttrs.addFlashAttribute("error", "Formato de fecha inválido");
                return "redirect:/doctor/citas/" + id;
            }

            // Validar que la fecha no sea anterior a hoy (si es una reprogramación)
            if (nuevaFecha.isBefore(LocalDate.now())) {
                redirectAttrs.addFlashAttribute("error", "La fecha no puede ser anterior a hoy");
                return "redirect:/doctor/citas/" + id;
            }

            // Actualizar la fecha de la cita
            cita.setFecha(nuevaFecha);
            citaRepository.save(cita);

            // Buscar o crear historia médica
            HistoriaMedica historia = historiaMedicaRepository
                    .findByNumeroDocumentoPaciente(cita.getNumeroDocumentoPaciente())
                    .stream()
                    .filter(h -> h.getNumeroDocumentoDoctor().equals(dniDoctor) &&
                               h.getFecha().equals(nuevaFecha))
                    .findFirst()
                    .orElse(null);

            if (historia == null) {
                // Crear nueva historia médica
                historia = new HistoriaMedica();
                historia.setNumeroDocumentoPaciente(cita.getNumeroDocumentoPaciente());
                historia.setNumeroDocumentoDoctor(dniDoctor);
                historia.setFecha(nuevaFecha);
                System.out.println("📝 Creando nueva historia médica");
            } else {
                System.out.println("📝 Actualizando historia médica existente #" + historia.getIdHistoria());
            }

            // Actualizar campos de la historia médica
            historia.setDiagnostico(diagnostico);
            historia.setTratamiento(StringUtils.isNotBlank(tratamiento) ? tratamiento : null);
            historia.setObservaciones(StringUtils.isNotBlank(observaciones) ? observaciones : null);

            // Guardar historia médica
            historiaMedicaRepository.save(historia);

            System.out.println("✅ Cita y historia médica actualizadas exitosamente");
            System.out.println("   - Nueva fecha: " + nuevaFecha);
            System.out.println("   - Diagnóstico: " + diagnostico.substring(0, Math.min(50, diagnostico.length())) + "...");

            redirectAttrs.addFlashAttribute("success", "Cita modificada exitosamente");
            return "redirect:/doctor/citas/" + id;

        } catch (Exception e) {
            System.err.println("❌ Error al modificar cita: " + e.getMessage());
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al modificar la cita: " + e.getMessage());
            return "redirect:/doctor/citas/" + id;
        }
    }
}
