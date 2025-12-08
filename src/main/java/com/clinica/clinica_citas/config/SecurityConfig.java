package com.clinica.clinica_citas.config;

import com.clinica.clinica_citas.service.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    // ✔ Password encoder
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ✔ Autenticación principal
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // ✔ Manejo de error personalizado
    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        SimpleUrlAuthenticationFailureHandler failureHandler = new SimpleUrlAuthenticationFailureHandler();
        failureHandler.setDefaultFailureUrl("/login?error=true");
        failureHandler.setUseForward(false);
        return failureHandler;
    }

    // ✔ CONFIGURACIÓN PRINCIPAL DE SPRING SECURITY 6
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // Registrar nuestro authenticationProvider
        http.authenticationProvider(authenticationProvider());

        http
            .authorizeHttpRequests(auth -> auth
                // Rutas públicas
                .requestMatchers("/", "/bienvenido", "/login", "/register", "/forgot-password",
                                 "/recuperar-password", "/recuperar-password/**",
                                 "/css/**", "/js/**", "/images/**",
                                 "/debug-auth", "/hash-password", "/debug-usuarios", "/generate-sql-fix").permitAll()

                // Webhooks públicos (MercadoPago notifica sin autenticación)
                .requestMatchers("/webhook/**").permitAll()

                // Rutas de pago (requieren autenticación de paciente)
                .requestMatchers("/pago/**").hasRole("PACIENTE")

                // Rutas por rol
                .requestMatchers("/panelAdmin/**").hasRole("ADMIN")
                .requestMatchers("/panelDoc/**").hasRole("DOCTOR")
                .requestMatchers("/panelPac/**").hasRole("PACIENTE")

                // Rutas exclusivas del doctor (requieren autenticación)
                .requestMatchers("/doctor/**").hasRole("DOCTOR")

                // Rutas exclusivas del paciente (requieren autenticación)
                .requestMatchers("/especialidad/**", "/reservar-cita", "/paciente/**").hasRole("PACIENTE")

                // Todo lo demás requiere login
                .anyRequest().authenticated()
            )

            // LOGIN
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/redirectByRole", true)
                .failureHandler(authenticationFailureHandler())
                .permitAll()
            )

            // LOGOUT
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            // CSRF DESACTIVADO PARA FORMULARIOS NORMALES
            .csrf(csrf -> csrf.disable())

            // Acceso denegado
            .exceptionHandling(exception ->
                exception.accessDeniedPage("/access-denied")
            );

        return http.build();
    }
}
