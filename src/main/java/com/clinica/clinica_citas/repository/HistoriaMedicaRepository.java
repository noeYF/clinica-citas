package com.clinica.clinica_citas.repository;

import com.clinica.clinica_citas.model.HistoriaMedica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HistoriaMedicaRepository extends JpaRepository<HistoriaMedica, Integer> {

    List<HistoriaMedica> findByNumeroDocumentoPaciente(String numeroDocumentoPaciente);

    List<HistoriaMedica> findByNumeroDocumentoDoctor(String numeroDocumentoDoctor);

    List<HistoriaMedica> findByFecha(LocalDate fecha);

    List<HistoriaMedica> findByNumeroDocumentoPacienteOrderByFechaDesc(String numeroDocumentoPaciente);
}
