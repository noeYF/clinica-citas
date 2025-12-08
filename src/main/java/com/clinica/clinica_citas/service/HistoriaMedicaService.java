package com.clinica.clinica_citas.service;

import com.clinica.clinica_citas.model.HistoriaMedica;
import com.clinica.clinica_citas.repository.HistoriaMedicaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HistoriaMedicaService {

    private final HistoriaMedicaRepository historiaMedicaRepository;

    public HistoriaMedicaService(HistoriaMedicaRepository historiaMedicaRepository) {
        this.historiaMedicaRepository = historiaMedicaRepository;
    }

    /**
     * Obtener el historial médico completo de un paciente
     */
    public List<HistoriaMedica> obtenerHistorialPorPaciente(String numeroDocumentoPaciente) {
        return historiaMedicaRepository.findByNumeroDocumentoPaciente(numeroDocumentoPaciente);
    }

    /**
     * Obtener el historial médico ordenado por fecha descendente
     */
    public List<HistoriaMedica> obtenerHistorialOrdenadoPorFecha(String numeroDocumentoPaciente) {
        return historiaMedicaRepository.findByNumeroDocumentoPacienteOrderByFechaDesc(numeroDocumentoPaciente);
    }
}
