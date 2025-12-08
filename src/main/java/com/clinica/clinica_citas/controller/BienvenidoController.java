package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Especialidad;
import com.clinica.clinica_citas.model.Paciente;
import com.clinica.clinica_citas.repository.EspecialidadRepository;
import com.clinica.clinica_citas.repository.PacienteRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class BienvenidoController {

    private final PacienteRepository pacienteRepository;
    private final EspecialidadRepository especialidadRepository;

    public BienvenidoController(PacienteRepository pacienteRepository,
                               EspecialidadRepository especialidadRepository) {
        this.pacienteRepository = pacienteRepository;
        this.especialidadRepository = especialidadRepository;
    }

    @GetMapping("/bienvenido")
    public String mostrarBienvenida(Authentication auth, Model model) {

        // Si el usuario está autenticado, cargar sus datos
        if (auth != null && auth.isAuthenticated()) {
            String numeroDocumento = auth.getName(); // El username es el DNI

            // Buscar el paciente por su número de documento
            Paciente paciente = pacienteRepository.findById(numeroDocumento).orElse(null);

            if (paciente != null && paciente.getPersona() != null) {
                model.addAttribute("nombrePaciente", paciente.getPersona().getNombre());
                model.addAttribute("isAuthenticated", true);
            } else {
                model.addAttribute("isAuthenticated", false);
            }
        } else {
            model.addAttribute("isAuthenticated", false);
        }

        // Cargar todas las especialidades para mostrarlas en la página
        List<Especialidad> especialidades = especialidadRepository.findAll();
        model.addAttribute("especialidades", especialidades);

        return "bienvenido";
    }
}
