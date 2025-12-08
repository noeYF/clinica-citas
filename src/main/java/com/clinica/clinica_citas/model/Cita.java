package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "cita")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cita")
    private Integer idCita;

    @Column(name = "numero_documento_paciente", length = 12, nullable = false)
    @NotBlank(message = "El número de documento del paciente es obligatorio")
    private String numeroDocumentoPaciente;

    @Column(name = "numero_documento_doctor", length = 12, nullable = false)
    @NotBlank(message = "El número de documento del doctor es obligatorio")
    private String numeroDocumentoDoctor;

    @Column(name = "fecha", nullable = false)
    @NotNull(message = "La fecha de la cita es obligatoria")
    private LocalDate fecha;

    @Column(name = "hora", nullable = false)
    @NotNull(message = "La hora de la cita es obligatoria")
    private LocalTime hora;

    @Column(name = "estado", length = 10, nullable = false)
    @NotBlank(message = "El estado de la cita es obligatorio")
    @Pattern(regexp = "^(PENDIENTE|ATENDIDA|CANCELADA)$",
             message = "El estado debe ser PENDIENTE, ATENDIDA o CANCELADA")
    private String estado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "numero_documento_paciente", insertable = false, updatable = false)
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "numero_documento_doctor", insertable = false, updatable = false)
    private Doctor doctor;
}
