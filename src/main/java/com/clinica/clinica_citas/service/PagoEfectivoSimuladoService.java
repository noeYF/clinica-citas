package com.clinica.clinica_citas.service;

import com.clinica.clinica_citas.model.Pago;
import com.clinica.clinica_citas.repository.PagoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Random;

@Service
public class PagoEfectivoSimuladoService {

    @Autowired
    private PagoRepository pagoRepository;

    /**
     * Genera un código CIP falso para simulación
     * Formato: CIP-PE-XXXXXX (6 dígitos aleatorios)
     */
    public String generarCIPFalso() {
        Random random = new Random();
        int numeroAleatorio = 100000 + random.nextInt(900000); // Genera número entre 100000 y 999999
        return "CIP-PE-" + numeroAleatorio;
    }

    /**
     * Simula un pago exitoso con PagoEfectivo
     * Crea un registro en la tabla pago con estado PAGADO
     */
    @Transactional
    public Pago simularPagoExitoso(Integer idCita, BigDecimal monto) {
        System.out.println("========================================");
        System.out.println("🟢 SIMULANDO PAGO EXITOSO - PagoEfectivo");
        System.out.println("   ID Cita: " + idCita);
        System.out.println("   Monto: S/ " + monto);

        // Verificar que no exista ya un pago para esta cita
        if (pagoRepository.existsByIdCita(idCita)) {
            System.out.println("⚠️ Ya existe un pago para esta cita, eliminándolo para la simulación");
            pagoRepository.findByIdCita(idCita).ifPresent(pago -> pagoRepository.delete(pago));
        }

        // Generar CIP falso
        String cipFalso = generarCIPFalso();
        System.out.println("   CIP Generado: " + cipFalso);

        // Crear registro de pago
        Pago pago = new Pago();
        pago.setIdCita(idCita);
        pago.setMonto(monto);
        pago.setFecha(LocalDate.now());
        pago.setMetodoPago("Pago_Efectivo");
        pago.setEstadoPago("PAGADO");
        pago.setTransactionId(cipFalso);
        pago.setExternalReference("SIMULADO-CITA-" + idCita);

        pago = pagoRepository.save(pago);

        System.out.println("✅ Pago simulado creado exitosamente en BD");
        System.out.println("   ID Pago: " + pago.getIdPago());
        System.out.println("   Estado: PAGADO");
        System.out.println("========================================");

        return pago;
    }

    /**
     * Simula un pago rechazado con PagoEfectivo
     * Crea un registro en la tabla pago con estado RECHAZADO
     */
    @Transactional
    public Pago simularPagoRechazado(Integer idCita, BigDecimal monto) {
        System.out.println("========================================");
        System.out.println("🔴 SIMULANDO PAGO RECHAZADO - PagoEfectivo");
        System.out.println("   ID Cita: " + idCita);
        System.out.println("   Monto: S/ " + monto);

        // Verificar que no exista ya un pago para esta cita
        if (pagoRepository.existsByIdCita(idCita)) {
            System.out.println("⚠️ Ya existe un pago para esta cita, eliminándolo para la simulación");
            pagoRepository.findByIdCita(idCita).ifPresent(pago -> pagoRepository.delete(pago));
        }

        // Generar CIP falso
        String cipFalso = generarCIPFalso();
        System.out.println("   CIP Generado: " + cipFalso);

        // Crear registro de pago
        Pago pago = new Pago();
        pago.setIdCita(idCita);
        pago.setMonto(monto);
        pago.setFecha(LocalDate.now());
        pago.setMetodoPago("Pago_Efectivo");
        pago.setEstadoPago("RECHAZADO");
        pago.setTransactionId(cipFalso);
        pago.setExternalReference("SIMULADO-RECHAZADO-CITA-" + idCita);

        pago = pagoRepository.save(pago);

        System.out.println("❌ Pago simulado creado con estado RECHAZADO");
        System.out.println("   ID Pago: " + pago.getIdPago());
        System.out.println("   Estado: RECHAZADO");
        System.out.println("========================================");

        return pago;
    }

    /**
     * Obtiene información del pago por ID de cita
     */
    public Pago obtenerPagoPorCita(Integer idCita) {
        return pagoRepository.findByIdCita(idCita).orElse(null);
    }
}
