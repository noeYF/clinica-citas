package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.service.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
public class RegisterController {

    private final AuthService authService;

    public RegisterController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/register")
    public String mostrarFormularioRegistro() {
        return "register";
    }

    @PostMapping("/register")
    public String registrarPaciente(@RequestParam(value = "tipoDocumento", defaultValue = "DNI") String tipoDocumento,
                                    @RequestParam String dni,
                                    @RequestParam String nombre,
                                    @RequestParam String apellido,
                                    @RequestParam String correo,
                                    @RequestParam(required = false) String celular,
                                    @RequestParam String contrasena,
                                    @RequestParam String confirmPassword,
                                    Model model,
                                    RedirectAttributes redirectAttrs) {

        // Validar todos los campos
        Map<String, String> errors = authService.validateRegistration(
                tipoDocumento, dni, nombre, apellido, correo, celular, contrasena, confirmPassword
        );

        // Si hay errores, volver al formulario con los errores y los valores ingresados
        if (!errors.isEmpty()) {
            String errorMessage = String.join(". ", errors.values());
            model.addAttribute("error", errorMessage);

            // Mantener los valores ingresados
            model.addAttribute("tipoDocumento", tipoDocumento);
            model.addAttribute("dni", dni);
            model.addAttribute("nombre", nombre);
            model.addAttribute("apellido", apellido);
            model.addAttribute("correo", correo);
            model.addAttribute("celular", celular);

            return "register";
        }

        try {
            // Registrar el paciente
            authService.registerPaciente(tipoDocumento, dni, nombre, apellido, correo, celular, contrasena);

            // Redirigir al login con mensaje de éxito
            model.addAttribute("success", "¡Registro exitoso! Tu cuenta ha sido creada. Ahora puedes iniciar sesión.");
            return "register";

        } catch (Exception e) {
            model.addAttribute("error", "Ocurrió un error al registrar tu cuenta. Por favor, intenta nuevamente.");

            // Mantener los valores ingresados
            model.addAttribute("tipoDocumento", tipoDocumento);
            model.addAttribute("dni", dni);
            model.addAttribute("nombre", nombre);
            model.addAttribute("apellido", apellido);
            model.addAttribute("correo", correo);
            model.addAttribute("celular", celular);

            return "register";
        }
    }
}
