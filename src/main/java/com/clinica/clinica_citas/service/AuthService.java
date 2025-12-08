package com.clinica.clinica_citas.service;

import com.clinica.clinica_citas.model.Login;
import com.clinica.clinica_citas.model.Paciente;
import com.clinica.clinica_citas.model.Persona;
import com.clinica.clinica_citas.repository.LoginRepository;
import com.clinica.clinica_citas.repository.PacienteRepository;
import com.clinica.clinica_citas.repository.PersonaRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private final PersonaRepository personaRepository;
    private final LoginRepository loginRepository;
    private final PacienteRepository pacienteRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    // Patrones de validación
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Z])(?=.*[0-9]).{8,}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern DNI_PATTERN = Pattern.compile("^[0-9]{8}$");
    private static final Pattern EXT_PATTERN = Pattern.compile("^[0-9]{8,12}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]{2,25}$");
    private static final Pattern CELULAR_PATTERN = Pattern.compile("^[0-9]{9}$");

    public AuthService(PersonaRepository personaRepository,
                      LoginRepository loginRepository,
                      PacienteRepository pacienteRepository,
                      BCryptPasswordEncoder passwordEncoder) {
        this.personaRepository = personaRepository;
        this.loginRepository = loginRepository;
        this.pacienteRepository = pacienteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Valida los datos de registro del usuario
     * @return Map con errores (vacío si no hay errores)
     */
    public Map<String, String> validateRegistration(String tipoDocumento, String dni, String nombre,
                                                    String apellido, String correo, String celular,
                                                    String contrasena, String confirmPassword) {
        Map<String, String> errors = new HashMap<>();

        // Validar tipo de documento y DNI
        if (StringUtils.isBlank(tipoDocumento)) {
            errors.put("tipoDocumento", "El tipo de documento es obligatorio");
        }

        if (StringUtils.isBlank(dni)) {
            errors.put("dni", "El número de documento es obligatorio");
        } else {
            if ("DNI".equals(tipoDocumento) && !DNI_PATTERN.matcher(dni).matches()) {
                errors.put("dni", "El DNI debe tener exactamente 8 dígitos numéricos");
            } else if ("EXT".equals(tipoDocumento) && !EXT_PATTERN.matcher(dni).matches()) {
                errors.put("dni", "El documento de extranjero debe tener entre 8 y 12 dígitos numéricos");
            }

            // Verificar si el documento ya existe
            if (personaRepository.existsById(dni)) {
                errors.put("dni", "Ya existe una persona registrada con este documento");
            }
        }

        // Validar nombre
        if (StringUtils.isBlank(nombre)) {
            errors.put("nombre", "El nombre es obligatorio");
        } else if (!NAME_PATTERN.matcher(nombre).matches()) {
            errors.put("nombre", "El nombre solo puede contener letras y espacios (2-25 caracteres)");
        }

        // Validar apellido
        if (StringUtils.isBlank(apellido)) {
            errors.put("apellido", "El apellido es obligatorio");
        } else if (!NAME_PATTERN.matcher(apellido).matches()) {
            errors.put("apellido", "El apellido solo puede contener letras y espacios (2-25 caracteres)");
        }

        // Validar correo
        if (StringUtils.isBlank(correo)) {
            errors.put("correo", "El correo electrónico es obligatorio");
        } else if (!EMAIL_PATTERN.matcher(correo).matches()) {
            errors.put("correo", "El formato del correo electrónico no es válido");
        } else {
            // Verificar si el correo ya está registrado
            if (personaRepository.findByCorreo(correo).isPresent()) {
                errors.put("correo", "Este correo electrónico ya está registrado");
            }
        }

        // Validar celular (opcional)
        if (StringUtils.isNotBlank(celular) && !CELULAR_PATTERN.matcher(celular).matches()) {
            errors.put("celular", "El celular debe tener exactamente 9 dígitos");
        }

        // Validar contraseña
        if (StringUtils.isBlank(contrasena)) {
            errors.put("contrasena", "La contraseña es obligatoria");
        } else if (!PASSWORD_PATTERN.matcher(contrasena).matches()) {
            errors.put("contrasena", "La contraseña debe tener al menos 8 caracteres, una mayúscula y un número");
        }

        // Validar confirmación de contraseña
        if (StringUtils.isBlank(confirmPassword)) {
            errors.put("confirmPassword", "Debe confirmar la contraseña");
        } else if (!contrasena.equals(confirmPassword)) {
            errors.put("confirmPassword", "Las contraseñas no coinciden");
        }

        return errors;
    }

    /**
     * Registra un nuevo paciente en el sistema
     */
    @Transactional
    public void registerPaciente(String tipoDocumento, String dni, String nombre, String apellido,
                                 String correo, String celular, String contrasena) {
        // Crear Persona
        Persona persona = new Persona();
        persona.setNumeroDocumento(dni);
        persona.setTipoDocumento(tipoDocumento);
        persona.setNombre(nombre.trim());
        persona.setApellido(apellido.trim());
        persona.setCorreo(correo.trim().toLowerCase());

        if (StringUtils.isNotBlank(celular)) {
            persona.setCelular(celular.trim());
        }

        personaRepository.save(persona);

        // Crear Login con contraseña hasheada
        Login login = new Login();
        login.setNumeroDocumento(dni);
        login.setContrasena(passwordEncoder.encode(contrasena));
        login.setIdRol(3); // ROL_PACIENTE (id = 3)
        loginRepository.save(login);

        // Crear Paciente con estado NUEVO
        Paciente paciente = new Paciente();
        paciente.setNumeroDocumento(dni);
        paciente.setEstado("NUEVO");
        pacienteRepository.save(paciente);
    }

    /**
     * Valida el formato de una contraseña
     */
    public boolean isValidPassword(String password) {
        return StringUtils.isNotBlank(password) && PASSWORD_PATTERN.matcher(password).matches();
    }

    /**
     * Valida el formato de un correo electrónico
     */
    public boolean isValidEmail(String email) {
        return StringUtils.isNotBlank(email) && EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Verifica si un documento ya está registrado
     */
    public boolean documentExists(String documento) {
        return personaRepository.existsById(documento);
    }

    /**
     * Verifica si un correo ya está registrado
     */
    public boolean emailExists(String correo) {
        return personaRepository.findByCorreo(correo).isPresent();
    }
}
