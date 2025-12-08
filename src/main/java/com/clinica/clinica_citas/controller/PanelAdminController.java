package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Cita;
import com.clinica.clinica_citas.model.Horario;
import com.clinica.clinica_citas.model.Paciente;
import com.clinica.clinica_citas.model.Doctor;
import com.clinica.clinica_citas.model.Especialidad;
import com.clinica.clinica_citas.model.Persona;
import com.clinica.clinica_citas.repository.CitaRepository;
import com.clinica.clinica_citas.repository.HorarioRepository;
import com.clinica.clinica_citas.repository.PacienteRepository;
import com.clinica.clinica_citas.repository.DoctorRepository;
import com.clinica.clinica_citas.repository.EspecialidadRepository;
import com.clinica.clinica_citas.repository.PersonaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Controller
public class PanelAdminController {

    private final CitaRepository citaRepository;
    private final HorarioRepository horarioRepository;
    private final PacienteRepository pacienteRepository;
    private final DoctorRepository doctorRepository;
    private final EspecialidadRepository especialidadRepository;
    private final PersonaRepository personaRepository;

    public PanelAdminController(CitaRepository citaRepository,
                                HorarioRepository horarioRepository,
                                PacienteRepository pacienteRepository,
                                DoctorRepository doctorRepository,
                                EspecialidadRepository especialidadRepository,
                                PersonaRepository personaRepository) {
        this.citaRepository = citaRepository;
        this.horarioRepository = horarioRepository;
        this.pacienteRepository = pacienteRepository;
        this.doctorRepository = doctorRepository;
        this.especialidadRepository = especialidadRepository;
        this.personaRepository = personaRepository;
    }

    // ========== DASHBOARD ==========
    @GetMapping("/panelAdmin")
    public String dashboard(Model model, Authentication authentication) {
        LocalDate hoy = LocalDate.now();

        // Obtener nombre del administrador autenticado
        addAdminNameToModel(model, authentication);

        // Estadísticas del dashboard
        long pacientesAtendidosHoy = citaRepository.findByFecha(hoy).stream()
                .filter(c -> "ATENDIDA".equals(c.getEstado()))
                .count();

        long citasProximas = citaRepository.findByFecha(hoy).stream()
                .filter(c -> "PENDIENTE".equals(c.getEstado()))
                .count();

        long medicosDisponibles = doctorRepository.count();

        // Lista de pacientes recientes (últimos 5)
        List<Paciente> pacientesRecientes = pacienteRepository.findAll().stream()
                .limit(5)
                .toList();

        // Cargar todos los datos necesarios para los modales
        List<Doctor> doctores = doctorRepository.findAll();
        List<Paciente> todosPacientes = pacienteRepository.findAll();
        List<Cita> citas = citaRepository.findAll().stream().limit(20).toList();
        List<Horario> horarios = horarioRepository.findAll();

        model.addAttribute("pacientesAtendidosHoy", pacientesAtendidosHoy);
        model.addAttribute("citasProximas", citasProximas);
        model.addAttribute("medicosDisponibles", medicosDisponibles);
        model.addAttribute("pacientesRecientes", pacientesRecientes);
        model.addAttribute("doctores", doctores);
        model.addAttribute("pacientes", todosPacientes);
        model.addAttribute("citas", citas);
        model.addAttribute("horarios", horarios);

        return "panelAdmin/PanelAdministrador";
    }

    // ========== BÚSQUEDA DE PACIENTES ==========
    @GetMapping("/panelAdmin/pacientes/buscar")
    public String buscarPacientes(@RequestParam(required = false) String searchTerm, Model model, Authentication authentication) {
        addAdminNameToModel(model, authentication);
        List<Paciente> pacientes;

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            // Buscar por DNI o nombre
            pacientes = pacienteRepository.findAll().stream()
                    .filter(p -> p.getNumeroDocumento().contains(searchTerm) ||
                               (p.getPersona() != null &&
                                (p.getPersona().getNombre().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                 p.getPersona().getApellido().toLowerCase().contains(searchTerm.toLowerCase()))))
                    .toList();
        } else {
            pacientes = pacienteRepository.findAll().stream().limit(10).toList();
        }

        // Agregar datos necesarios para los modales
        model.addAttribute("pacientes", pacientes);
        model.addAttribute("pacientesRecientes", null); // No mostrar pacientes recientes cuando hay búsqueda
        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("doctores", doctorRepository.findAll());
        model.addAttribute("citas", citaRepository.findAll().stream().limit(20).toList());
        model.addAttribute("horarios", horarioRepository.findAll());

        // Estadísticas
        LocalDate hoy = LocalDate.now();
        long pacientesAtendidosHoy = citaRepository.findByFecha(hoy).stream()
                .filter(c -> "ATENDIDA".equals(c.getEstado())).count();
        long citasProximas = citaRepository.findByFecha(hoy).stream()
                .filter(c -> "PENDIENTE".equals(c.getEstado())).count();
        model.addAttribute("pacientesAtendidosHoy", pacientesAtendidosHoy);
        model.addAttribute("citasProximas", citasProximas);
        model.addAttribute("medicosDisponibles", doctorRepository.count());

        return "panelAdmin/PanelAdministrador";
    }

    // ========== GESTIÓN DE CITAS ==========
    @GetMapping("/panelAdmin/citas")
    public String citas(Model model,
                       @RequestParam(required = false) String fecha,
                       @RequestParam(required = false) String estado,
                       Authentication authentication) {
        addAdminNameToModel(model, authentication);
        List<Cita> citas;

        if (fecha != null && !fecha.isEmpty()) {
            LocalDate fechaBusqueda = LocalDate.parse(fecha);
            citas = citaRepository.findByFecha(fechaBusqueda);

            if (estado != null && !estado.isEmpty() && !"TODOS".equals(estado)) {
                citas = citas.stream()
                        .filter(c -> estado.equals(c.getEstado()))
                        .toList();
            }
        } else {
            citas = citaRepository.findAll().stream().limit(20).toList();
        }

        model.addAttribute("citas", citas);
        model.addAttribute("doctores", doctorRepository.findAll());
        model.addAttribute("pacientes", pacienteRepository.findAll());
        model.addAttribute("horarios", horarioRepository.findAll());
        model.addAttribute("fechaFiltro", fecha);
        model.addAttribute("estadoFiltro", estado);

        // Estadísticas
        LocalDate hoy = LocalDate.now();
        model.addAttribute("pacientesAtendidosHoy", citaRepository.findByFecha(hoy).stream()
                .filter(c -> "ATENDIDA".equals(c.getEstado())).count());
        model.addAttribute("citasProximas", citaRepository.findByFecha(hoy).stream()
                .filter(c -> "PENDIENTE".equals(c.getEstado())).count());
        model.addAttribute("medicosDisponibles", doctorRepository.count());

        return "panelAdmin/PanelAdministrador";
    }

    // ========== BÚSQUEDA DE CITAS ==========
    @GetMapping("/panelAdmin/citas/buscar")
    public String buscarCitas(@RequestParam(required = false) String searchTerm,
                              Model model,
                              Authentication authentication) {
        addAdminNameToModel(model, authentication);

        List<Cita> citas;

        try {
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                String search = searchTerm.trim();

                // Buscar por: DNI paciente, nombre paciente, fecha, o médico
                citas = citaRepository.findAll().stream()
                        .filter(c -> {
                            // Buscar por DNI del paciente
                            if (c.getNumeroDocumentoPaciente() != null &&
                                c.getNumeroDocumentoPaciente().contains(search)) {
                                return true;
                            }

                            // Buscar por nombre del paciente
                            if (c.getPaciente() != null && c.getPaciente().getPersona() != null) {
                                String nombrePaciente = c.getPaciente().getPersona().getNombre() + " " +
                                                       c.getPaciente().getPersona().getApellido();
                                if (nombrePaciente.toLowerCase().contains(search.toLowerCase())) {
                                    return true;
                                }
                            }

                            // Buscar por DNI del doctor
                            if (c.getNumeroDocumentoDoctor() != null &&
                                c.getNumeroDocumentoDoctor().contains(search)) {
                                return true;
                            }

                            // Buscar por nombre del doctor
                            if (c.getDoctor() != null && c.getDoctor().getPersona() != null) {
                                String nombreDoctor = c.getDoctor().getPersona().getNombre() + " " +
                                                     c.getDoctor().getPersona().getApellido();
                                if (nombreDoctor.toLowerCase().contains(search.toLowerCase())) {
                                    return true;
                                }
                            }

                            // Buscar por fecha
                            if (c.getFecha() != null) {
                                String fechaStr = c.getFecha().toString();
                                if (fechaStr.contains(search)) {
                                    return true;
                                }
                            }

                            return false;
                        })
                        .toList();
            } else {
                // Si no hay término de búsqueda, mostrar las últimas 20 citas
                citas = citaRepository.findAll().stream().limit(20).toList();
            }
        } catch (Exception e) {
            // En caso de error, retornar lista vacía
            citas = List.of();
            model.addAttribute("error", "Error en la búsqueda: " + e.getMessage());
        }

        // Agregar datos necesarios para el template
        model.addAttribute("citas", citas);
        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("doctores", doctorRepository.findAll());
        model.addAttribute("pacientes", pacienteRepository.findAll());
        model.addAttribute("horarios", horarioRepository.findAll());

        // Estadísticas del dashboard
        LocalDate hoy = LocalDate.now();
        model.addAttribute("pacientesAtendidosHoy", citaRepository.findByFecha(hoy).stream()
                .filter(c -> "ATENDIDA".equals(c.getEstado())).count());
        model.addAttribute("citasProximas", citaRepository.findByFecha(hoy).stream()
                .filter(c -> "PENDIENTE".equals(c.getEstado())).count());
        model.addAttribute("medicosDisponibles", doctorRepository.count());

        return "panelAdmin/PanelAdministrador";
    }

    @PostMapping("/panelAdmin/citas/crear")
    public String crearCita(@RequestParam String numeroDocumentoPaciente,
                           @RequestParam String numeroDocumentoDoctor,
                           @RequestParam String fecha,
                           @RequestParam String hora,
                           RedirectAttributes redirectAttrs) {
        try {
            Cita cita = new Cita();
            cita.setNumeroDocumentoPaciente(numeroDocumentoPaciente);
            cita.setNumeroDocumentoDoctor(numeroDocumentoDoctor);
            cita.setFecha(LocalDate.parse(fecha));
            cita.setHora(LocalTime.parse(hora));
            cita.setEstado("PENDIENTE");

            citaRepository.save(cita);
            redirectAttrs.addFlashAttribute("success", "Cita creada exitosamente");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Error al crear la cita: " + e.getMessage());
        }

        return "redirect:/panelAdmin/citas";
    }

    @PostMapping("/panelAdmin/citas/eliminar/{id}")
    public String eliminarCita(@PathVariable Integer id, RedirectAttributes redirectAttrs) {
        try {
            citaRepository.deleteById(id);
            redirectAttrs.addFlashAttribute("success", "Cita eliminada exitosamente");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Error al eliminar la cita");
        }

        return "redirect:/panelAdmin/citas";
    }

    @PostMapping("/panelAdmin/citas/reprogramar/{id}")
    public String reprogramarCita(@PathVariable Integer id,
                                  @RequestParam String fecha,
                                  @RequestParam String hora,
                                  RedirectAttributes redirectAttrs) {
        try {
            Cita cita = citaRepository.findById(id).orElseThrow();
            cita.setFecha(LocalDate.parse(fecha));
            cita.setHora(LocalTime.parse(hora));
            citaRepository.save(cita);

            redirectAttrs.addFlashAttribute("success", "Cita reprogramada exitosamente");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Error al reprogramar la cita");
        }

        return "redirect:/panelAdmin/citas";
    }

    // ========== REPORTES ==========
    @GetMapping("/panelAdmin/reportes")
    public String reportes(Model model,
                          @RequestParam(required = false) String fechaInicio,
                          @RequestParam(required = false) String fechaFin,
                          @RequestParam(required = false) String doctor,
                          @RequestParam(required = false) String especialidad,
                          Authentication authentication) {
        addAdminNameToModel(model, authentication);
        // Estadísticas generales
        long totalPacientes = pacienteRepository.count();
        long totalCitas = citaRepository.count();
        long citasCanceladas = citaRepository.findByEstado("CANCELADA").size();
        long doctoresActivos = doctorRepository.count();

        model.addAttribute("totalPacientes", totalPacientes);
        model.addAttribute("totalCitas", totalCitas);
        model.addAttribute("citasCanceladas", citasCanceladas);
        model.addAttribute("doctoresActivos", doctoresActivos);
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("doctor", doctor);
        model.addAttribute("especialidad", especialidad);

        // Datos para modales
        model.addAttribute("doctores", doctorRepository.findAll());
        model.addAttribute("pacientes", pacienteRepository.findAll());
        model.addAttribute("citas", citaRepository.findAll().stream().limit(20).toList());
        model.addAttribute("horarios", horarioRepository.findAll());

        // Estadísticas dashboard
        LocalDate hoy = LocalDate.now();
        model.addAttribute("pacientesAtendidosHoy", citaRepository.findByFecha(hoy).stream()
                .filter(c -> "ATENDIDA".equals(c.getEstado())).count());
        model.addAttribute("citasProximas", citaRepository.findByFecha(hoy).stream()
                .filter(c -> "PENDIENTE".equals(c.getEstado())).count());
        model.addAttribute("medicosDisponibles", doctoresActivos);

        return "panelAdmin/PanelAdministrador";
    }

    // ========== GESTIÓN DE HORARIOS ==========
    @GetMapping("/panelAdmin/gestion")
    public String gestion(Model model, Authentication authentication) {
        addAdminNameToModel(model, authentication);
        List<Horario> horarios = horarioRepository.findAll();
        List<Doctor> doctores = doctorRepository.findAll();

        model.addAttribute("horarios", horarios);
        model.addAttribute("doctores", doctores);
        model.addAttribute("pacientes", pacienteRepository.findAll());
        model.addAttribute("citas", citaRepository.findAll().stream().limit(20).toList());

        // Estadísticas dashboard
        LocalDate hoy = LocalDate.now();
        model.addAttribute("pacientesAtendidosHoy", citaRepository.findByFecha(hoy).stream()
                .filter(c -> "ATENDIDA".equals(c.getEstado())).count());
        model.addAttribute("citasProximas", citaRepository.findByFecha(hoy).stream()
                .filter(c -> "PENDIENTE".equals(c.getEstado())).count());
        model.addAttribute("medicosDisponibles", doctorRepository.count());

        return "panelAdmin/PanelAdministrador";
    }

    @PostMapping("/panelAdmin/horarios/crear")
    public String crearHorario(@RequestParam String numeroDocumentoDoctor,
                              @RequestParam String diaSemana,
                              @RequestParam String horaInicio,
                              @RequestParam String horaFin,
                              Authentication auth,
                              RedirectAttributes redirectAttrs) {
        try {
            LocalTime inicio = LocalTime.parse(horaInicio);
            LocalTime fin = LocalTime.parse(horaFin);

            // Validar que la hora de fin sea posterior a la hora de inicio
            if (!fin.isAfter(inicio)) {
                redirectAttrs.addFlashAttribute("error", "La hora de fin debe ser posterior a la hora de inicio");
                return "redirect:/panelAdmin/gestion";
            }

            // Calcular la duración en minutos
            long duracionMinutos = java.time.Duration.between(inicio, fin).toMinutes();

            // Validar que la duración sea al menos de 30 minutos
            if (duracionMinutos < 30) {
                redirectAttrs.addFlashAttribute("error", "La duración del horario debe ser de al menos 30 minutos. Duración actual: " + duracionMinutos + " minutos");
                return "redirect:/panelAdmin/gestion";
            }

            // Validar que la duración no exceda 60 minutos (1 hora)
            if (duracionMinutos > 60) {
                redirectAttrs.addFlashAttribute("error", "La duración del horario no puede exceder 1 hora. Duración actual: " + duracionMinutos + " minutos");
                return "redirect:/panelAdmin/gestion";
            }

            Horario horario = new Horario();
            horario.setNumeroDocumentoDoctor(numeroDocumentoDoctor);
            horario.setNumeroDocumentoAdmin(auth.getName()); // DNI del admin autenticado
            horario.setDiaSemana(diaSemana.toUpperCase());
            horario.setHoraInicio(inicio);
            horario.setHoraFin(fin);

            horarioRepository.save(horario);
            redirectAttrs.addFlashAttribute("success", "Horario creado exitosamente (duración: " + duracionMinutos + " minutos)");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Error al crear el horario: " + e.getMessage());
        }

        return "redirect:/panelAdmin/gestion";
    }

    @PostMapping("/panelAdmin/horarios/eliminar/{id}")
    public String eliminarHorario(@PathVariable Integer id, RedirectAttributes redirectAttrs) {
        try {
            horarioRepository.deleteById(id);
            redirectAttrs.addFlashAttribute("success", "Horario eliminado exitosamente");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Error al eliminar el horario");
        }

        return "redirect:/panelAdmin/gestion";
    }

    // ========== REPORTES IMPRIMIBLES ==========

    /**
     * Vista imprimible de reporte general
     */
    @GetMapping("/panelAdmin/reportes/general")
    public String reporteGeneral(Model model) {
        // Estadísticas generales
        long totalPacientes = pacienteRepository.count();
        long totalCitas = citaRepository.count();
        long citasCanceladas = citaRepository.findByEstado("CANCELADA").size();
        long doctoresActivos = doctorRepository.count();

        LocalDate hoy = LocalDate.now();
        long citasHoy = citaRepository.findByFecha(hoy).size();
        long citasAtendidas = citaRepository.findByEstado("ATENDIDA").size();
        long citasPendientes = citaRepository.findByEstado("PENDIENTE").size();

        model.addAttribute("totalPacientes", totalPacientes);
        model.addAttribute("totalCitas", totalCitas);
        model.addAttribute("citasCanceladas", citasCanceladas);
        model.addAttribute("citasAtendidas", citasAtendidas);
        model.addAttribute("citasPendientes", citasPendientes);
        model.addAttribute("doctoresActivos", doctoresActivos);
        model.addAttribute("citasHoy", citasHoy);
        model.addAttribute("fechaReporte", hoy);

        return "panelAdmin/reportes/reporteGeneral";
    }

    /**
     * Vista imprimible de reporte con filtros
     * Maneja todos los errores y siempre retorna una vista válida
     */
    @GetMapping("/panelAdmin/reportes/preview")
    public String reportePreview(Model model,
                                 @RequestParam(required = false) String fechaInicio,
                                 @RequestParam(required = false) String fechaFin,
                                 @RequestParam(required = false) String doctor,
                                 @RequestParam(required = false) String especialidad) {

        List<Cita> citasFiltradas;

        try {
            citasFiltradas = citaRepository.findAll();

            // Aplicar filtros de forma segura
            if (fechaInicio != null && !fechaInicio.trim().isEmpty()) {
                try {
                    LocalDate inicio = LocalDate.parse(fechaInicio);
                    citasFiltradas = citasFiltradas.stream()
                            .filter(c -> c.getFecha() != null && !c.getFecha().isBefore(inicio))
                            .toList();
                } catch (Exception e) {
                    // Ignorar error de parseo de fecha
                }
            }

            if (fechaFin != null && !fechaFin.trim().isEmpty()) {
                try {
                    LocalDate fin = LocalDate.parse(fechaFin);
                    citasFiltradas = citasFiltradas.stream()
                            .filter(c -> c.getFecha() != null && !c.getFecha().isAfter(fin))
                            .toList();
                } catch (Exception e) {
                    // Ignorar error de parseo de fecha
                }
            }

            if (doctor != null && !doctor.trim().isEmpty()) {
                String doctorDni = doctor.trim();
                citasFiltradas = citasFiltradas.stream()
                        .filter(c -> c.getNumeroDocumentoDoctor() != null &&
                                   c.getNumeroDocumentoDoctor().equals(doctorDni))
                        .toList();
            }

            if (especialidad != null && !especialidad.trim().isEmpty()) {
                String especialidadBuscar = especialidad.trim().toLowerCase();
                citasFiltradas = citasFiltradas.stream()
                        .filter(c -> {
                            try {
                                return c.getDoctor() != null &&
                                       c.getDoctor().getEspecialidad() != null &&
                                       c.getDoctor().getEspecialidad().getNombreEspecialidad() != null &&
                                       c.getDoctor().getEspecialidad().getNombreEspecialidad()
                                           .toLowerCase().contains(especialidadBuscar);
                            } catch (Exception e) {
                                return false;
                            }
                        })
                        .toList();
            }
        } catch (Exception e) {
            // Si hay error, retornar lista vacía
            citasFiltradas = List.of();
        }

        // Calcular estadísticas de forma segura
        long totalCitas = citasFiltradas.size();
        long citasPendientes = citasFiltradas.stream()
                .filter(c -> c.getEstado() != null && "PENDIENTE".equals(c.getEstado()))
                .count();
        long citasAtendidas = citasFiltradas.stream()
                .filter(c -> c.getEstado() != null && "ATENDIDA".equals(c.getEstado()))
                .count();
        long citasCanceladas = citasFiltradas.stream()
                .filter(c -> c.getEstado() != null && "CANCELADA".equals(c.getEstado()))
                .count();

        // Agregar atributos al modelo
        model.addAttribute("citas", citasFiltradas);
        model.addAttribute("totalCitas", totalCitas);
        model.addAttribute("citasPendientes", citasPendientes);
        model.addAttribute("citasAtendidas", citasAtendidas);
        model.addAttribute("citasCanceladas", citasCanceladas);
        model.addAttribute("fechaInicio", fechaInicio != null ? fechaInicio : "");
        model.addAttribute("fechaFin", fechaFin != null ? fechaFin : "");
        model.addAttribute("doctor", doctor != null ? doctor : "");
        model.addAttribute("especialidad", especialidad != null ? especialidad : "");
        model.addAttribute("fechaReporte", LocalDate.now());

        return "panelAdmin/reportes/reporteFiltro";
    }

    // ========== HELPER METHOD ==========
    private void addAdminNameToModel(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String dni = authentication.getName();
            Optional<Persona> persona = personaRepository.findByNumeroDocumento(dni);
            if (persona.isPresent()) {
                String nombreCompleto = persona.get().getNombre() + " " + persona.get().getApellido();
                model.addAttribute("adminName", nombreCompleto);
            } else {
                model.addAttribute("adminName", "Administrador");
            }
        } else {
            model.addAttribute("adminName", "Administrador");
        }
    }
}
