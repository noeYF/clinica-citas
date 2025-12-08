package com.clinica.clinica_citas.repository;

import com.clinica.clinica_citas.model.CodigoVerificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CodigoVerificacionRepository extends JpaRepository<CodigoVerificacion, Integer> {

    Optional<CodigoVerificacion> findByCorreoAndCodigoAndUsadoFalseAndFechaExpiracionAfter(
            String correo,
            String codigo,
            LocalDateTime fechaActual
    );

    List<CodigoVerificacion> findByCorreo(String correo);

    void deleteByFechaExpiracionBefore(LocalDateTime fecha);
}
