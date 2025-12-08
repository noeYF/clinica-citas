package com.clinica.clinica_citas.repository;

import com.clinica.clinica_citas.model.Cita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Integer> {

    // Métodos básicos de búsqueda
    List<Cita> findByNumeroDocumentoPaciente(String numeroDocumentoPaciente);

    List<Cita> findByNumeroDocumentoDoctor(String numeroDocumentoDoctor);

    List<Cita> findByFecha(LocalDate fecha);

    List<Cita> findByEstado(String estado);

    List<Cita> findByNumeroDocumentoDoctorAndFecha(String numeroDocumentoDoctor, LocalDate fecha);

    List<Cita> findByNumeroDocumentoPacienteAndEstado(String numeroDocumentoPaciente, String estado);

    List<Cita> findByNumeroDocumentoDoctorAndEstado(String numeroDocumentoDoctor, String estado);

    // Métodos para validar disponibilidad de horarios
    boolean existsByNumeroDocumentoDoctorAndFechaAndHora(String numeroDocumentoDoctor, LocalDate fecha, LocalTime hora);

    boolean existsByNumeroDocumentoPacienteAndFechaAndHora(String numeroDocumentoPaciente, LocalDate fecha, LocalTime hora);

    /**
     * QUERY PERSONALIZADA PARA PANEL DEL DOCTOR
     * Usa TRIM para manejar espacios en blanco en DNI
     * Usa comparación de fecha directa
     */
    @Query(value = "SELECT c.* FROM cita c " +
                   "WHERE TRIM(c.numero_documento_doctor) = TRIM(:dniDoctor) " +
                   "AND c.fecha = :fecha " +
                   "ORDER BY c.hora ASC",
           nativeQuery = true)
    List<Cita> buscarCitasPorDoctorYFechaNative(@Param("dniDoctor") String dniDoctor,
                                                 @Param("fecha") LocalDate fecha);

    /**
     * VERSIÓN JPQL ALTERNATIVA
     */
    @Query("SELECT c FROM Cita c " +
           "WHERE TRIM(c.numeroDocumentoDoctor) = TRIM(:dniDoctor) " +
           "AND c.fecha = :fecha " +
           "ORDER BY c.hora ASC")
    List<Cita> buscarCitasPorDoctorYFechaJPQL(@Param("dniDoctor") String dniDoctor,
                                               @Param("fecha") LocalDate fecha);

    /**
     * MÉTODO DE RESPALDO SIN TRIM
     */
    @Query("SELECT c FROM Cita c " +
           "WHERE c.numeroDocumentoDoctor = :dniDoctor " +
           "AND c.fecha = :fecha " +
           "ORDER BY c.hora ASC")
    List<Cita> buscarCitasSimple(@Param("dniDoctor") String dniDoctor,
                                  @Param("fecha") LocalDate fecha);

    /**
     * MÉTODO DE EMERGENCIA: Busca con LIKE para encontrar DNI que contenga el valor
     */
    @Query("SELECT c FROM Cita c " +
           "WHERE c.numeroDocumentoDoctor LIKE CONCAT('%', :dniDoctor, '%') " +
           "AND c.fecha = :fecha " +
           "ORDER BY c.hora ASC")
    List<Cita> buscarCitasConLike(@Param("dniDoctor") String dniDoctor,
                                   @Param("fecha") LocalDate fecha);

    /**
     * MÉTODO DEBUG: Buscar todas las citas de una fecha
     */
    @Query("SELECT c FROM Cita c WHERE c.fecha = :fecha ORDER BY c.hora ASC")
    List<Cita> buscarTodasPorFecha(@Param("fecha") LocalDate fecha);
}
