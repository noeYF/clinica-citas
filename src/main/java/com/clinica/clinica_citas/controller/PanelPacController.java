package com.clinica.clinica_citas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PanelPacController {

    @GetMapping("/panelPac")
    public String panelPaciente() {
        return "panelPac/index";   // Ruta a tu archivo HTML de Paciente
    }
}

