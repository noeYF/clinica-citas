package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Cita;
import com.clinica.clinica_citas.service.CitaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    @PostMapping("/reservar-cita")
    public String reservarCita(@RequestParam String numeroDocumentoPaciente,
                              @RequestParam String numeroDocumentoDoctor,
                              @RequestParam String fecha,
                              @RequestParam String hora,
                              @RequestParam Integer idEspecialidad,
                              Authentication auth,
                              RedirectAttributes redirectAttrs,
                              Model model) {

        // Verificar que el usuario autenticado es el mismo que intenta reservar
        if (auth == null || !auth.getName().equals(numeroDocumentoPaciente)) {
            redirectAttrs.addFlashAttribute("error", "No tienes permiso para realizar esta acción");
            return "redirect:/bienvenido";
        }

        try {
            // Parsear fecha y hora
            LocalDate fechaCita = LocalDate.parse(fecha);
            LocalTime horaCita = LocalTime.parse(hora);

            // Crear la cita SIN pago (el pago se hará después)
            Cita cita = citaService.crearCitaSinPago(
                    numeroDocumentoPaciente,
                    numeroDocumentoDoctor,
                    fechaCita,
                    horaCita
            );

            // Redirigir al sistema de pagos con el ID de la cita recién creada
            return "redirect:/pago/seleccionar/" + cita.getIdCita();

        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error",
                    "Error al reservar la cita: " + e.getMessage());
            return "redirect:/especialidad/" + idEspecialidad;
        }
    }
}
