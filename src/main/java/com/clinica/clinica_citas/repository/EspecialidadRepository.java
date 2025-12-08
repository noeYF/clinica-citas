package com.clinica.clinica_citas.repository;

import com.clinica.clinica_citas.model.Especialidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EspecialidadRepository extends JpaRepository<Especialidad, Integer> {

    Optional<Especialidad> findByNombreEspecialidad(String nombreEspecialidad);

    boolean existsByNombreEspecialidad(String nombreEspecialidad);
}
