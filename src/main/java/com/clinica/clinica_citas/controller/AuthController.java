package com.clinica.clinica_citas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "logout", required = false) String logout,
                       @RequestParam(value = "success", required = false) String success,
                       Model model) {

        if (error != null) {
            if ("true".equals(error)) {
                model.addAttribute("error", "DNI o contraseña incorrectos. Por favor, verifique sus credenciales.");
            }
        }

        if (logout != null) {
            if ("true".equals(logout)) {
                model.addAttribute("success", "Has cerrado sesión correctamente.");
            }
        }

        if (success != null) {
            model.addAttribute("success", success);
        }

        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}
