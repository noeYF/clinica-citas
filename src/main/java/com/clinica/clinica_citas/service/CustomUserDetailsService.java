package com.clinica.clinica_citas.service;

import com.clinica.clinica_citas.model.Login;
import com.clinica.clinica_citas.model.Rol;
import com.clinica.clinica_citas.repository.LoginRepository;
import com.clinica.clinica_citas.repository.RolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private LoginRepository loginRepository;

    @Autowired
    private RolRepository rolRepository;

    @Override
    public UserDetails loadUserByUsername(String numeroDocumento) throws UsernameNotFoundException {
        System.out.println("====================================");
        System.out.println("🔍 CustomUserDetailsService - loadUserByUsername");
        System.out.println("DNI buscado: " + numeroDocumento);

        Login login = loginRepository.findByNumeroDocumento(numeroDocumento);

        if (login == null) {
            System.out.println("❌ Usuario NO encontrado en BD");
            System.out.println("====================================");
            throw new UsernameNotFoundException("Usuario no encontrado: " + numeroDocumento);
        }

        System.out.println("✅ Usuario encontrado en BD");
        System.out.println("   - DNI: " + login.getNumeroDocumento());
        System.out.println("   - ID Rol: " + login.getIdRol());
        System.out.println("   - Password hash length: " + login.getContrasena().length());
        System.out.println("   - Password starts with BCrypt: " +
            (login.getContrasena().startsWith("$2a$") || login.getContrasena().startsWith("$2b$")));

        Rol rol = rolRepository.findById(login.getIdRol())
                .orElseThrow(() -> {
                    System.out.println("❌ Rol NO encontrado para id_rol: " + login.getIdRol());
                    System.out.println("====================================");
                    return new UsernameNotFoundException("Rol no encontrado para el usuario");
                });

        System.out.println("✅ Rol encontrado");
        System.out.println("   - ID Rol: " + rol.getIdRol());
        System.out.println("   - Nombre Rol: " + rol.getNombreRol());

        // IMPORTANTE: Usar .authorities() para mantener el prefijo ROLE_
        // Spring Security requiere que los roles tengan el formato "ROLE_XXX"
        // NO usar .roles() porque elimina el prefijo ROLE_
        UserDetails userDetails = User.builder()
                .username(login.getNumeroDocumento())
                .password(login.getContrasena())
                .authorities(rol.getNombreRol())  // Mantiene "ROLE_ADMIN", "ROLE_DOCTOR", etc.
                .build();

        System.out.println("✅ UserDetails creado correctamente");
        System.out.println("   - Username: " + userDetails.getUsername());
        System.out.println("   - Authorities: " + userDetails.getAuthorities());
        System.out.println("====================================");

        return userDetails;
    }
}
