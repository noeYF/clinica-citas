package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Paciente;
import com.clinica.clinica_citas.model.Persona;
import com.clinica.clinica_citas.repository.PacienteRepository;
import com.clinica.clinica_citas.repository.PersonaRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/paciente/cuenta")
public class PacienteCuentaController {

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private PersonaRepository personaRepository;

    /**
     * Muestra el formulario para modificar la cuenta del paciente
     */
    @GetMapping("/modificar")
    public String mostrarFormularioModificar(Authentication authentication, Model model, RedirectAttributes redirectAttrs) {
        try {
            // Obtener DNI del usuario autenticado
            String dniLogueado = authentication.getName();
            System.out.println("📝 Mostrando formulario de modificación de cuenta para: " + dniLogueado);

            // Buscar paciente con su persona
            Paciente paciente = pacienteRepository.findById(dniLogueado)
                    .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

            if (paciente.getPersona() == null) {
                throw new RuntimeException("No se encontró la información personal del paciente");
            }

            // Pasar datos al modelo
            model.addAttribute("paciente", paciente);
            model.addAttribute("persona", paciente.getPersona());

            System.out.println("✅ Datos cargados: " + paciente.getPersona().getNombre() + " " + paciente.getPersona().getApellido());

            return "paciente/modificar-cuenta";

        } catch (Exception e) {
            System.err.println("❌ Error al cargar formulario de modificación: " + e.getMessage());
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al cargar la información de la cuenta");
            return "redirect:/panelPac";
        }
    }

    /**
     * Procesa la modificación de la cuenta del paciente
     */
    @PostMapping("/modificar")
    @Transactional
    public String procesarModificacion(
            Authentication authentication,
            @RequestParam String tipoDocumento,
            @RequestParam String nombre,
            @RequestParam String apellido,
            @RequestParam(required = false) String celular,
            @RequestParam(required = false) String direccion,
            @RequestParam(required = false) String correo,
            @RequestParam(required = false) String fechaNacimiento,
            @RequestParam(required = false) String sexo,
            @RequestParam(required = false) String grupoSanguineo,
            RedirectAttributes redirectAttrs) {

        try {
            // Obtener DNI del usuario autenticado
            String dniLogueado = authentication.getName();
            System.out.println("🔄 Procesando modificación de cuenta para: " + dniLogueado);

            // Validaciones básicas
            if (StringUtils.isBlank(tipoDocumento) || StringUtils.isBlank(nombre) || StringUtils.isBlank(apellido)) {
                redirectAttrs.addFlashAttribute("error", "Los campos tipo de documento, nombre y apellido son obligatorios");
                return "redirect:/paciente/cuenta/modificar";
            }

            nombre = nombre.trim();
            apellido = apellido.trim();

            // Validar longitud de campos
            if (nombre.length() < 2 || nombre.length() > 25) {
                redirectAttrs.addFlashAttribute("error", "El nombre debe tener entre 2 y 25 caracteres");
                return "redirect:/paciente/cuenta/modificar";
            }

            if (apellido.length() < 2 || apellido.length() > 25) {
                redirectAttrs.addFlashAttribute("error", "El apellido debe tener entre 2 y 25 caracteres");
                return "redirect:/paciente/cuenta/modificar";
            }

            // Validar celular si se proporciona
            if (StringUtils.isNotBlank(celular)) {
                celular = celular.trim();
                if (!celular.matches("^[0-9]{9}$")) {
                    redirectAttrs.addFlashAttribute("error", "El celular debe tener exactamente 9 dígitos");
                    return "redirect:/paciente/cuenta/modificar";
                }
            }

            // Validar correo si se proporciona
            if (StringUtils.isNotBlank(correo)) {
                correo = correo.trim();
                if (!correo.contains("@")) {
                    redirectAttrs.addFlashAttribute("error", "El correo electrónico no es válido");
                    return "redirect:/paciente/cuenta/modificar";
                }
                if (correo.length() > 50) {
                    redirectAttrs.addFlashAttribute("error", "El correo no puede exceder 50 caracteres");
                    return "redirect:/paciente/cuenta/modificar";
                }
            }

            // Validar dirección si se proporciona
            if (StringUtils.isNotBlank(direccion)) {
                direccion = direccion.trim();
                if (direccion.length() > 70) {
                    redirectAttrs.addFlashAttribute("error", "La dirección no puede exceder 70 caracteres");
                    return "redirect:/paciente/cuenta/modificar";
                }
            }

            // Validar grupo sanguíneo si se proporciona
            if (StringUtils.isNotBlank(grupoSanguineo)) {
                grupoSanguineo = grupoSanguineo.trim();
                if (!grupoSanguineo.matches("^(A|B|AB|O)[+-]$")) {
                    redirectAttrs.addFlashAttribute("error", "El grupo sanguíneo no es válido");
                    return "redirect:/paciente/cuenta/modificar";
                }
            }

            // Buscar persona y paciente
            Persona persona = personaRepository.findById(dniLogueado)
                    .orElseThrow(() -> new RuntimeException("Persona no encontrada"));

            Paciente paciente = pacienteRepository.findById(dniLogueado)
                    .orElseThrow(() -> new RuntimeException("Paciente no encontrado"));

            // Actualizar datos de Persona
            persona.setTipoDocumento(tipoDocumento);
            persona.setNombre(nombre);
            persona.setApellido(apellido);
            persona.setCelular(StringUtils.isNotBlank(celular) ? celular : null);
            persona.setDireccion(StringUtils.isNotBlank(direccion) ? direccion : null);
            persona.setCorreo(StringUtils.isNotBlank(correo) ? correo : null);

            // Actualizar datos de Paciente
            if (StringUtils.isNotBlank(fechaNacimiento)) {
                try {
                    LocalDate fecha = LocalDate.parse(fechaNacimiento);
                    if (fecha.isAfter(LocalDate.now())) {
                        redirectAttrs.addFlashAttribute("error", "La fecha de nacimiento no puede ser futura");
                        return "redirect:/paciente/cuenta/modificar";
                    }
                    paciente.setFechaNacimiento(fecha);
                } catch (Exception e) {
                    redirectAttrs.addFlashAttribute("error", "Formato de fecha inválido");
                    return "redirect:/paciente/cuenta/modificar";
                }
            }

            paciente.setSexo(StringUtils.isNotBlank(sexo) ? sexo : null);
            paciente.setGrupoSanguineo(StringUtils.isNotBlank(grupoSanguineo) ? grupoSanguineo : null);

            // Guardar cambios (transacción única)
            personaRepository.save(persona);
            pacienteRepository.save(paciente);

            System.out.println("✅ Cuenta actualizada exitosamente para: " + dniLogueado);
            redirectAttrs.addFlashAttribute("success", "Cuenta actualizada exitosamente");
            return "redirect:/paciente/cuenta/modificar";

        } catch (Exception e) {
            System.err.println("❌ Error al modificar cuenta: " + e.getMessage());
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al actualizar la cuenta: " + e.getMessage());
            return "redirect:/paciente/cuenta/modificar";
        }
    }
}
