package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Login;
import com.clinica.clinica_citas.model.Paciente;
import com.clinica.clinica_citas.model.Persona;
import com.clinica.clinica_citas.repository.LoginRepository;
import com.clinica.clinica_citas.repository.PacienteRepository;
import com.clinica.clinica_citas.repository.PersonaRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegisterController {

    private final PersonaRepository personaRepository;
    private final LoginRepository loginRepository;
    private final PacienteRepository pacienteRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public RegisterController(PersonaRepository personaRepository, LoginRepository loginRepository,
                              PacienteRepository pacienteRepository, BCryptPasswordEncoder passwordEncoder) {
        this.personaRepository = personaRepository;
        this.loginRepository = loginRepository;
        this.pacienteRepository = pacienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/register")
    public String mostrarFormularioRegistro() {
        return "register";
    }

    @PostMapping("/register")
    public String registrarPaciente(@RequestParam String dni,
                                    @RequestParam String nombre,
                                    @RequestParam String apellido,
                                    @RequestParam String correo,
                                    @RequestParam String contrasena,
                                    RedirectAttributes redirectAttrs) {

        if (StringUtils.isBlank(nombre) || StringUtils.isBlank(apellido)) {
            redirectAttrs.addFlashAttribute("error", "El nombre y apellido son obligatorios.");
            return "redirect:/register";
        }

        if (!StringUtils.contains(correo, "@")) {
            redirectAttrs.addFlashAttribute("error", "El correo no es válido.");
            return "redirect:/register";
        }

        if (StringUtils.length(contrasena) < 6) {
            redirectAttrs.addFlashAttribute("error", "La contraseña debe tener al menos 6 caracteres.");
            return "redirect:/register";
        }

        if (personaRepository.existsById(dni)) {
            redirectAttrs.addFlashAttribute("error", "Ya existe una persona registrada con ese DNI.");
            return "redirect:/register";
        }

        Persona persona = new Persona();
        persona.setNumeroDocumento(dni);
        persona.setNombre(nombre.trim());
        persona.setApellido(apellido.trim());
        persona.setCorreo(correo.trim());
        persona.setTipoDocumento("DNI");
        personaRepository.save(persona);

        Login login = new Login();
        login.setNumeroDocumento(dni);
        login.setContrasena(passwordEncoder.encode(contrasena));
        login.setIdRol(3);
        loginRepository.save(login);

        Paciente paciente = new Paciente();
        paciente.setNumeroDocumento(dni);
        paciente.setEstado("NUEVO");
        pacienteRepository.save(paciente);

        redirectAttrs.addFlashAttribute("success", "Registro exitoso. Ahora puedes iniciar sesión.");
        return "redirect:/login";
    }
}
