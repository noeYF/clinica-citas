package com.clinica.clinica_citas.repository;

import com.clinica.clinica_citas.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {

    Optional<Pago> findByIdCita(Integer idCita);

    List<Pago> findByEstadoPago(String estadoPago);

    List<Pago> findByFecha(LocalDate fecha);

    List<Pago> findByMetodoPago(String metodoPago);

    Optional<Pago> findByTransactionId(String transactionId);

    Optional<Pago> findByExternalReference(String externalReference);

    boolean existsByIdCita(Integer idCita);
}
