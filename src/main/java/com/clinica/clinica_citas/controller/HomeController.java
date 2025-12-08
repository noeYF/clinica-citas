package com.clinica.clinica_citas.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "redirect:/bienvenido";
    }

    @GetMapping("/redirectByRole")
    public String redirectByRole(Authentication auth) {

        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return "redirect:/panelAdmin";
        } else if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_DOCTOR"))) {
            return "redirect:/panelDoc";
        } else if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_PACIENTE"))) {
            return "redirect:/bienvenido";  // Redirigir a página de bienvenida
        }

        return "redirect:/login";
    }
}
