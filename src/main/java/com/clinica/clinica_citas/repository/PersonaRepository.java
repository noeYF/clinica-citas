package com.clinica.clinica_citas.repository;

import com.clinica.clinica_citas.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonaRepository extends JpaRepository<Persona, String> {

    Optional<Persona> findByNumeroDocumento(String numeroDocumento);

    Optional<Persona> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}
