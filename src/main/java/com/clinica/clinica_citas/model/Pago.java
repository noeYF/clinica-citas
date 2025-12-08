package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "pago")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Integer idPago;

    @Column(name = "id_cita", unique = true, nullable = false)
    @NotNull(message = "La cita es obligatoria")
    private Integer idCita;

    @Column(name = "monto", nullable = false, precision = 7, scale = 2)
    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    @DecimalMax(value = "15000.00", message = "El monto no puede exceder 15000.00")
    private BigDecimal monto;

    @Column(name = "fecha", nullable = false)
    @NotNull(message = "La fecha de pago es obligatoria")
    @PastOrPresent(message = "La fecha de pago no puede ser futura")
    private LocalDate fecha;

    @Column(name = "metodo_pago", length = 15, nullable = false)
    @NotBlank(message = "El método de pago es obligatorio")
    @Pattern(regexp = "^(TARJETA|Pago_Efectivo)$",
             message = "El método de pago debe ser TARJETA o Pago_Efectivo")
    private String metodoPago;

    @Column(name = "estado_pago", length = 10, nullable = false)
    @NotBlank(message = "El estado del pago es obligatorio")
    @Pattern(regexp = "^(PENDIENTE|PAGADO|RECHAZADO)$",
             message = "El estado del pago debe ser PENDIENTE, PAGADO o RECHAZADO")
    private String estadoPago;

    // Campos para integración con pasarelas de pago
    @Column(name = "transaction_id", length = 255)
    private String transactionId; // ID de Stripe PaymentIntent o MercadoPago Preference

    @Column(name = "external_reference", length = 255)
    private String externalReference; // Referencia externa para tracking

    @Column(name = "fecha_limite")
    private LocalDate fechaLimite; // Para PagoEfectivo - fecha límite de pago

    @Column(name = "ticket_url", length = 500)
    private String ticketUrl; // URL del ticket de MercadoPago

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_cita", insertable = false, updatable = false)
    private Cita cita;
}
