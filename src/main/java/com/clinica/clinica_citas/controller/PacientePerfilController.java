package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Paciente;
import com.clinica.clinica_citas.model.Persona;
import com.clinica.clinica_citas.repository.PacienteRepository;
import com.clinica.clinica_citas.repository.PersonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/panelPac/perfil")
public class PacientePerfilController {

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private PersonaRepository personaRepository;

    @GetMapping
    public String mostrarPerfil(Authentication auth, Model model) {
        String numeroDocumento = auth.getName();

        Paciente paciente = pacienteRepository.findById(numeroDocumento).orElse(null);
        if (paciente == null) {
            return "redirect:/panelPac";
        }

        Persona persona = personaRepository.findById(numeroDocumento).orElse(null);
        model.addAttribute("paciente", paciente);
        model.addAttribute("persona", persona);

        return "panelPac/perfil";
    }

    @PostMapping("/guardar")
    public String guardarCambios(@ModelAttribute Persona persona,
                                 @ModelAttribute Paciente paciente,
                                 Authentication auth) {
        String numeroDocumento = auth.getName();

        try {
            Persona personaBD = personaRepository.findById(numeroDocumento).orElse(null);
            if (personaBD != null) {
                personaBD.setNombre(persona.getNombre());
                personaBD.setApellido(persona.getApellido());
                personaBD.setCelular(persona.getCelular());
                personaBD.setCorreo(persona.getCorreo());
                personaRepository.save(personaBD);
            }

            Paciente pacienteBD = pacienteRepository.findById(numeroDocumento).orElse(null);
            if (pacienteBD != null) {
                pacienteBD.setEstado(paciente.getEstado());
                pacienteBD.setGrupoSanguineo(paciente.getGrupoSanguineo());
                pacienteBD.setSexo(paciente.getSexo());
                pacienteBD.setFechaNacimiento(paciente.getFechaNacimiento());

                pacienteBD.setPersona(personaBD);

                pacienteRepository.save(pacienteBD);
            }

            return "redirect:/panelPac/perfil?exito";

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/panelPac/perfil?error";
        }
    }
}
