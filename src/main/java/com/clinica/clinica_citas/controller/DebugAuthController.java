package com.clinica.clinica_citas.controller;

import com.clinica.clinica_citas.model.Login;
import com.clinica.clinica_citas.model.Rol;
import com.clinica.clinica_citas.repository.LoginRepository;
import com.clinica.clinica_citas.repository.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

/**
 * Controlador de diagnóstico temporal para verificar autenticación
 * ELIMINAR EN PRODUCCIÓN
 */
@Controller
public class DebugAuthController {

    @Autowired
    private LoginRepository loginRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * Endpoint para verificar si un usuario existe y validar su contraseña
     * http://localhost:8080/debug-auth?dni=99999999&password=tupassword
     */
    @GetMapping("/debug-auth")
    @ResponseBody
    public Map<String, Object> debugAuth(@RequestParam String dni,
                                         @RequestParam String password) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 1. Buscar usuario en BD
            Login login = loginRepository.findByNumeroDocumento(dni);

            if (login == null) {
                result.put("error", "Usuario NO encontrado en BD");
                result.put("dni_buscado", dni);
                return result;
            }

            result.put("usuario_existe", true);
            result.put("dni", login.getNumeroDocumento());
            result.put("password_hash_bd", login.getContrasena());
            result.put("id_rol", login.getIdRol());

            // 2. Buscar rol
            Rol rol = rolRepository.findById(login.getIdRol()).orElse(null);

            if (rol == null) {
                result.put("error_rol", "Rol NO encontrado para id_rol: " + login.getIdRol());
            } else {
                result.put("rol_nombre", rol.getNombreRol());
                result.put("rol_id", rol.getIdRol());
            }

            // 3. Verificar contraseña
            String passwordIngresada = password;
            String passwordHashBD = login.getContrasena();

            boolean passwordMatch = passwordEncoder.matches(passwordIngresada, passwordHashBD);

            result.put("password_ingresada", passwordIngresada);
            result.put("password_match", passwordMatch);

            if (!passwordMatch) {
                result.put("error_password", "La contraseña NO coincide");
                result.put("sugerencia", "Verifica que la contraseña en BD esté hasheada con BCrypt");
            }

            // 4. Generar hash de la contraseña ingresada para comparación
            String nuevoHash = passwordEncoder.encode(passwordIngresada);
            result.put("nuevo_hash_generado", nuevoHash);
            result.put("nota", "Si quieres actualizar la contraseña en BD, usa el hash generado arriba");

            // 5. Verificar longitud del hash
            result.put("hash_bd_length", passwordHashBD.length());
            result.put("hash_bd_starts_with_$2", passwordHashBD.startsWith("$2a$") || passwordHashBD.startsWith("$2b$"));

            if (passwordHashBD.length() != 60) {
                result.put("warning", "El hash en BD NO tiene 60 caracteres. Puede que NO esté hasheado con BCrypt correctamente");
            }

        } catch (Exception e) {
            result.put("exception", e.getMessage());
            result.put("stacktrace", e.getStackTrace()[0].toString());
        }

        return result;
    }

    /**
     * Endpoint para generar hash BCrypt de una contraseña
     * http://localhost:8080/hash-password?password=tupassword
     */
    @GetMapping("/hash-password")
    @ResponseBody
    public Map<String, Object> hashPassword(@RequestParam String password) {
        Map<String, Object> result = new HashMap<>();

        String hash = passwordEncoder.encode(password);

        result.put("password_original", password);
        result.put("password_hash", hash);
        result.put("hash_length", hash.length());
        result.put("sql_update_ejemplo",
            "UPDATE login SET contrasena = '" + hash + "' WHERE numero_documento = 'TU_DNI'");

        return result;
    }

    /**
     * Endpoint para generar script SQL completo con hashes definitivos
     * http://localhost:8080/generate-sql-fix
     */
    @GetMapping("/generate-sql-fix")
    @ResponseBody
    public Map<String, Object> generateSqlFix() {
        Map<String, Object> result = new HashMap<>();

        // Generar hashes usando el MISMO passwordEncoder de la app
        String hashAdmin = passwordEncoder.encode("admin123");
        String hashDoctor = passwordEncoder.encode("doctor123");

        // Verificar que los hashes son válidos
        boolean adminValid = passwordEncoder.matches("admin123", hashAdmin);
        boolean doctorValid = passwordEncoder.matches("doctor123", hashDoctor);

        result.put("admin_password", "admin123");
        result.put("admin_hash", hashAdmin);
        result.put("admin_hash_valid", adminValid);

        result.put("doctor_password", "doctor123");
        result.put("doctor_hash", hashDoctor);
        result.put("doctor_hash_valid", doctorValid);

        // Generar SQL
        String sql = "-- Script SQL Definitivo - Generado desde Spring Boot\n\n";
        sql += "-- ADMIN (DNI: 99999999) → Password: admin123\n";
        sql += "UPDATE login SET contrasena = '" + hashAdmin + "' WHERE numero_documento = '99999999';\n\n";

        sql += "-- ADMIN (DNI: 12345678) → Password: admin123\n";
        sql += "UPDATE login SET contrasena = '" + hashAdmin + "' WHERE numero_documento = '12345678';\n\n";

        sql += "-- DOCTOR (DNI: 87654321) → Password: doctor123\n";
        sql += "UPDATE login SET contrasena = '" + hashDoctor + "' WHERE numero_documento = '87654321';\n\n";

        sql += "-- DOCTOR (DNI: 88888888) → Password: doctor123\n";
        sql += "UPDATE login SET contrasena = '" + hashDoctor + "' WHERE numero_documento = '88888888';\n\n";

        sql += "-- Verificar\n";
        sql += "SELECT numero_documento, id_rol, LENGTH(contrasena) as hash_length FROM login ORDER BY id_rol;\n";

        result.put("sql_script", sql);

        result.put("credentials", Map.of(
            "admin_dni", "99999999",
            "admin_password", "admin123",
            "doctor_dni", "87654321",
            "doctor_password", "doctor123"
        ));

        return result;
    }

    /**
     * Endpoint para listar todos los usuarios y sus roles
     * http://localhost:8080/debug-usuarios
     */
    @GetMapping("/debug-usuarios")
    @ResponseBody
    public Map<String, Object> debugUsuarios() {
        Map<String, Object> result = new HashMap<>();

        var logins = loginRepository.findAll();

        result.put("total_usuarios", logins.size());

        Map<String, Object> usuarios = new HashMap<>();

        for (Login login : logins) {
            Map<String, Object> userData = new HashMap<>();
            userData.put("dni", login.getNumeroDocumento());
            userData.put("id_rol", login.getIdRol());
            userData.put("password_hash_length", login.getContrasena().length());
            userData.put("password_starts_with_bcrypt",
                login.getContrasena().startsWith("$2a$") || login.getContrasena().startsWith("$2b$"));

            Rol rol = rolRepository.findById(login.getIdRol()).orElse(null);
            if (rol != null) {
                userData.put("rol_nombre", rol.getNombreRol());
            } else {
                userData.put("rol_nombre", "ROL NO ENCONTRADO");
            }

            usuarios.put(login.getNumeroDocumento(), userData);
        }

        result.put("usuarios", usuarios);

        return result;
    }
}
