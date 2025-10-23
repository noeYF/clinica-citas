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
        Login login = loginRepository.findByNumeroDocumento(numeroDocumento);

        if (login == null) {
            throw new UsernameNotFoundException("Usuario no encontrado: " + numeroDocumento);
        }

        // Buscar el rol correspondiente al usuario
        Rol rol = rolRepository.findById(login.getIdRol())
                .orElseThrow(() -> new UsernameNotFoundException("Rol no encontrado para el usuario"));

        return User.builder()
                .username(login.getNumeroDocumento())
                .password(login.getContrasena())
                .roles(rol.getNombreRol().replace("ROLE_", "")) // Spring añade ROLE_ automáticamente
                .build();
    }
}
