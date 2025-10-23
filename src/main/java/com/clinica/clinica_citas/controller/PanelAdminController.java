package com.clinica.clinica_citas.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PanelAdminController {

    @GetMapping("/panelAdmin")
    public String dashboard() {
        return "panelAdmin/index";   // Carga dashboard.html
    }


    @GetMapping("/panelAdmin/citas")
    public String citas() {
        return "panelAdmin/citas";  // Carga citas.html
    }

    @GetMapping("/panelAdmin/reportes")
    public String reportes() {
        return "panelAdmin/reportes";  // Carga reportes.html
    }

    @GetMapping("/panelAdmin/gestion")
    public String gestion() {
        return "panelAdmin/gestion";  // Carga gestion.html
    }
}
