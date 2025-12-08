package com.clinica.clinica_citas.repository;

import com.clinica.clinica_citas.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, String> {

    List<Doctor> findByIdEspecialidad(Integer idEspecialidad);

    boolean existsByNumColegiatura(String numColegiatura);
}
