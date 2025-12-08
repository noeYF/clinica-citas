package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "historiamedica")
public class HistoriaMedica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historia")
    private Integer idHistoria;

    @Column(name = "numero_documento_paciente", length = 12, nullable = false)
    @NotBlank(message = "El número de documento del paciente es obligatorio")
    private String numeroDocumentoPaciente;

    @Column(name = "numero_documento_doctor", length = 12, nullable = false)
    @NotBlank(message = "El número de documento del doctor es obligatorio")
    private String numeroDocumentoDoctor;

    @Column(name = "fecha", nullable = false)
    @NotNull(message = "La fecha es obligatoria")
    @PastOrPresent(message = "La fecha no puede ser futura")
    private LocalDate fecha;

    @Column(name = "diagnostico", nullable = false, length = 500)
    @NotBlank(message = "El diagnóstico es obligatorio")
    @Size(min = 5, max = 500, message = "El diagnóstico debe tener entre 5 y 500 caracteres")
    private String diagnostico;

    @Column(name = "tratamiento", length = 500)
    @Size(max = 500, message = "El tratamiento no puede exceder 500 caracteres")
    private String tratamiento;

    @Column(name = "observaciones", length = 500)
    @Size(max = 500, message = "Las observaciones no pueden exceder 500 caracteres")
    private String observaciones;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "numero_documento_paciente", insertable = false, updatable = false)
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "numero_documento_doctor", insertable = false, updatable = false)
    private Doctor doctor;
}
