package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.CodigoVerificacion;
import com.clinica.clinica_citas.model.Login;
import com.clinica.clinica_citas.model.Persona;
import com.clinica.clinica_citas.repository.CodigoVerificacionRepository;
import com.clinica.clinica_citas.repository.LoginRepository;
import com.clinica.clinica_citas.repository.PersonaRepository;
import com.clinica.clinica_citas.service.EmailService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Random;

@Controller
@RequestMapping("/recuperar-password")
public class RecuperacionPasswordController {

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private LoginRepository loginRepository;

    @Autowired
    private CodigoVerificacionRepository codigoRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * PASO 1: Mostrar formulario para ingresar correo
     * GET /recuperar-password
     */
    @GetMapping
    public String mostrarFormularioCorreo() {
        System.out.println("📧 Mostrando formulario de recuperación de contraseña");
        return "recuperacion/olvidaste-password";
    }

    /**
     * PASO 2: Procesar correo y enviar código de verificación
     * POST /recuperar-password/enviar-codigo
     */
    @PostMapping("/enviar-codigo")
    @Transactional
    public String enviarCodigoVerificacion(
            @RequestParam String correo,
            RedirectAttributes redirectAttrs) {
        try {
            System.out.println("📨 Procesando solicitud de código para: " + correo);

            // Validaciones básicas
            if (StringUtils.isBlank(correo)) {
                redirectAttrs.addFlashAttribute("error", "El correo es obligatorio");
                return "redirect:/recuperar-password";
            }

            correo = correo.trim().toLowerCase();

            if (!correo.contains("@") || !correo.contains(".")) {
                redirectAttrs.addFlashAttribute("error", "El correo electrónico no es válido");
                return "redirect:/recuperar-password";
            }

            // Verificar que el correo existe en la base de datos
            Persona persona = personaRepository.findByCorreo(correo)
                    .orElseThrow(() -> new RuntimeException("No existe una cuenta con este correo"));

            // Verificar que la persona tiene una cuenta de login
            Login login = loginRepository.findById(persona.getNumeroDocumento())
                    .orElseThrow(() -> new RuntimeException("No se encontró la cuenta de acceso"));

            // Generar código de 6 dígitos
            String codigo = generarCodigoAleatorio();
            System.out.println("🔐 Código generado: " + codigo + " para " + correo);

            // Crear registro de código de verificación
            CodigoVerificacion codigoVerificacion = new CodigoVerificacion();
            codigoVerificacion.setCorreo(correo);
            codigoVerificacion.setCodigo(codigo);
            codigoVerificacion.setFechaCreacion(LocalDateTime.now());
            codigoVerificacion.setFechaExpiracion(LocalDateTime.now().plusMinutes(10));
            codigoVerificacion.setUsado(false);

            codigoRepository.save(codigoVerificacion);

            // Enviar código por correo
            emailService.enviarCodigoVerificacion(correo, codigo);

            System.out.println("✅ Código enviado exitosamente a " + correo);
            redirectAttrs.addFlashAttribute("correo", correo);
            redirectAttrs.addFlashAttribute("success", "Código enviado a tu correo. Revisa tu bandeja de entrada.");
            return "redirect:/recuperar-password/verificar-codigo";

        } catch (RuntimeException e) {
            System.err.println("❌ Error: " + e.getMessage());
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/recuperar-password";
        } catch (Exception e) {
            System.err.println("❌ Error inesperado: " + e.getMessage());
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al enviar el código de verificación");
            return "redirect:/recuperar-password";
        }
    }

    /**
     * PASO 3: Mostrar formulario para ingresar código
     * GET /recuperar-password/verificar-codigo
     */
    @GetMapping("/verificar-codigo")
    public String mostrarFormularioVerificacion(Model model) {
        System.out.println("🔍 Mostrando formulario de verificación de código");

        // Si no hay correo en el modelo, redirigir al inicio
        if (!model.containsAttribute("correo")) {
            return "redirect:/recuperar-password";
        }

        return "recuperacion/verificar-codigo";
    }

    /**
     * PASO 4: Validar código ingresado
     * POST /recuperar-password/validar-codigo
     */
    @PostMapping("/validar-codigo")
    @Transactional
    public String validarCodigo(
            @RequestParam String correo,
            @RequestParam String codigo,
            RedirectAttributes redirectAttrs) {
        try {
            System.out.println("🔐 Validando código para: " + correo);

            // Validaciones básicas
            if (StringUtils.isBlank(correo) || StringUtils.isBlank(codigo)) {
                redirectAttrs.addFlashAttribute("error", "El correo y el código son obligatorios");
                redirectAttrs.addFlashAttribute("correo", correo);
                return "redirect:/recuperar-password/verificar-codigo";
            }

            correo = correo.trim().toLowerCase();
            codigo = codigo.trim();

            // Buscar código válido
            CodigoVerificacion codigoVerificacion = codigoRepository
                    .findByCorreoAndCodigoAndUsadoFalseAndFechaExpiracionAfter(
                            correo,
                            codigo,
                            LocalDateTime.now()
                    )
                    .orElseThrow(() -> new RuntimeException("Código inválido o expirado"));

            // Marcar código como usado
            codigoVerificacion.setUsado(true);
            codigoRepository.save(codigoVerificacion);

            System.out.println("✅ Código validado exitosamente para " + correo);
            redirectAttrs.addFlashAttribute("correo", correo);
            redirectAttrs.addFlashAttribute("success", "Código verificado. Ahora crea tu nueva contraseña.");
            return "redirect:/recuperar-password/nueva-password";

        } catch (RuntimeException e) {
            System.err.println("❌ Error: " + e.getMessage());
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            redirectAttrs.addFlashAttribute("correo", correo);
            return "redirect:/recuperar-password/verificar-codigo";
        } catch (Exception e) {
            System.err.println("❌ Error inesperado: " + e.getMessage());
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al validar el código");
            redirectAttrs.addFlashAttribute("correo", correo);
            return "redirect:/recuperar-password/verificar-codigo";
        }
    }

    /**
     * PASO 5: Mostrar formulario para nueva contraseña
     * GET /recuperar-password/nueva-password
     */
    @GetMapping("/nueva-password")
    public String mostrarFormularioNuevaPassword(Model model) {
        System.out.println("🔑 Mostrando formulario de nueva contraseña");

        // Si no hay correo en el modelo, redirigir al inicio
        if (!model.containsAttribute("correo")) {
            return "redirect:/recuperar-password";
        }

        return "recuperacion/restablecer-password";
    }

    /**
     * PASO 6: Actualizar contraseña
     * POST /recuperar-password/actualizar-password
     */
    @PostMapping("/actualizar-password")
    @Transactional
    public String actualizarPassword(
            @RequestParam String correo,
            @RequestParam String password,
            @RequestParam String confirmarPassword,
            RedirectAttributes redirectAttrs) {
        try {
            System.out.println("🔄 Actualizando contraseña para: " + correo);

            // Validaciones básicas
            if (StringUtils.isBlank(correo) || StringUtils.isBlank(password) || StringUtils.isBlank(confirmarPassword)) {
                redirectAttrs.addFlashAttribute("error", "Todos los campos son obligatorios");
                redirectAttrs.addFlashAttribute("correo", correo);
                return "redirect:/recuperar-password/nueva-password";
            }

            // Validar que las contraseñas coincidan
            if (!password.equals(confirmarPassword)) {
                redirectAttrs.addFlashAttribute("error", "Las contraseñas no coinciden");
                redirectAttrs.addFlashAttribute("correo", correo);
                return "redirect:/recuperar-password/nueva-password";
            }

            // Validar longitud mínima (8 caracteres)
            if (password.length() < 8) {
                redirectAttrs.addFlashAttribute("error", "La contraseña debe tener al menos 8 caracteres");
                redirectAttrs.addFlashAttribute("correo", correo);
                return "redirect:/recuperar-password/nueva-password";
            }

            // Validar al menos una mayúscula
            if (!password.matches(".*[A-Z].*")) {
                redirectAttrs.addFlashAttribute("error", "La contraseña debe contener al menos una letra mayúscula");
                redirectAttrs.addFlashAttribute("correo", correo);
                return "redirect:/recuperar-password/nueva-password";
            }

            // Validar al menos un número
            if (!password.matches(".*[0-9].*")) {
                redirectAttrs.addFlashAttribute("error", "La contraseña debe contener al menos un número");
                redirectAttrs.addFlashAttribute("correo", correo);
                return "redirect:/recuperar-password/nueva-password";
            }

            correo = correo.trim().toLowerCase();

            // Buscar persona por correo
            Persona persona = personaRepository.findByCorreo(correo)
                    .orElseThrow(() -> new RuntimeException("No se encontró la cuenta"));

            // Buscar y actualizar login
            Login login = loginRepository.findById(persona.getNumeroDocumento())
                    .orElseThrow(() -> new RuntimeException("No se encontró la cuenta de acceso"));

            // Encriptar y actualizar contraseña
            String passwordEncriptada = passwordEncoder.encode(password);
            login.setContrasena(passwordEncriptada);
            loginRepository.save(login);

            // Enviar correo de confirmación
            emailService.enviarConfirmacionCambioPassword(correo);

            System.out.println("✅ Contraseña actualizada exitosamente para " + correo);
            redirectAttrs.addFlashAttribute("success", "Contraseña actualizada con éxito. Ya puedes iniciar sesión.");
            return "redirect:/login";

        } catch (RuntimeException e) {
            System.err.println("❌ Error: " + e.getMessage());
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            redirectAttrs.addFlashAttribute("correo", correo);
            return "redirect:/recuperar-password/nueva-password";
        } catch (Exception e) {
            System.err.println("❌ Error inesperado: " + e.getMessage());
            e.printStackTrace();
            redirectAttrs.addFlashAttribute("error", "Error al actualizar la contraseña");
            redirectAttrs.addFlashAttribute("correo", correo);
            return "redirect:/recuperar-password/nueva-password";
        }
    }

    /**
     * Genera un código aleatorio de 6 dígitos
     */
    private String generarCodigoAleatorio() {
        Random random = new Random();
        int codigo = 100000 + random.nextInt(900000); // Genera número entre 100000 y 999999
        return String.valueOf(codigo);
    }
}
