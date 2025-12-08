package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Doctor;
import com.clinica.clinica_citas.model.Especialidad;
import com.clinica.clinica_citas.repository.DoctorRepository;
import com.clinica.clinica_citas.repository.EspecialidadRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class EspecialidadController {

    private final EspecialidadRepository especialidadRepository;
    private final DoctorRepository doctorRepository;

    public EspecialidadController(EspecialidadRepository especialidadRepository,
                                 DoctorRepository doctorRepository) {
        this.especialidadRepository = especialidadRepository;
        this.doctorRepository = doctorRepository;
    }

    @GetMapping("/especialidad/{idEspecialidad}")
    public String mostrarEspecialidad(@PathVariable Integer idEspecialidad,
                                     Authentication auth,
                                     Model model) {

        // Verificar que el usuario esté autenticado
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        // Obtener la especialidad
        Especialidad especialidad = especialidadRepository.findById(idEspecialidad)
                .orElse(null);

        if (especialidad == null) {
            return "redirect:/bienvenido";
        }

        // Obtener doctores de esa especialidad
        List<Doctor> doctores = doctorRepository.findByIdEspecialidad(idEspecialidad);

        // Añadir datos al modelo
        model.addAttribute("especialidad", especialidad);
        model.addAttribute("doctores", doctores);
        model.addAttribute("numeroDocumentoPaciente", auth.getName());

        // Redirigir a la vista de reservación
        return "reservacion";
    }
}
