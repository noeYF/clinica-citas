package com.clinica.clinica_citas.repository;

import com.clinica.clinica_citas.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonaRepository extends JpaRepository<Persona, String> {
}
