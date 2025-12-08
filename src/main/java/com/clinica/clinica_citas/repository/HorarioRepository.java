package com.clinica.clinica_citas.repository;

import com.clinica.clinica_citas.model.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Integer> {

    List<Horario> findByNumeroDocumentoDoctor(String numeroDocumentoDoctor);

    List<Horario> findByDiaSemana(String diaSemana);

    List<Horario> findByNumeroDocumentoDoctorAndDiaSemana(String numeroDocumentoDoctor, String diaSemana);
}
