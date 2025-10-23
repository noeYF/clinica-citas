package com.clinica.clinica_citas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PanelDocController {

    @GetMapping("/panelDoc")
    public String panelDoctor() {
        return "panelDoc/index";  // Ruta a tu archivo HTML de Doctor
    }
}

