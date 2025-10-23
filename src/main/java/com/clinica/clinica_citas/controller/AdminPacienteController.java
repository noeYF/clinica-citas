package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Paciente;
import com.clinica.clinica_citas.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class AdminPacienteController {

    @Autowired
    private PacienteRepository pacienteRepository;

    @GetMapping("/panelAdmin/pacientes")
    public String listarPacientes(Model model) {
        model.addAttribute("pacientes", pacienteRepository.findAll());
        return "panelAdmin/pacientes"; 
    }

    @GetMapping("/panelAdmin/pacientes/eliminar/{numeroDocumento}")
    public String eliminarPaciente(@PathVariable String numeroDocumento) {
        pacienteRepository.deleteById(numeroDocumento);
        return "redirect:/panelAdmin/pacientes";
    }
}
