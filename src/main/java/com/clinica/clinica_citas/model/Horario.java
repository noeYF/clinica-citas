package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalTime;

@Data
@Entity
@Table(name = "horario")
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_horario")
    private Integer idHorario;

    @Column(name = "numero_documento_doctor", length = 12, nullable = false)
    @NotBlank(message = "El número de documento del doctor es obligatorio")
    private String numeroDocumentoDoctor;

    @Column(name = "numero_documento_admin", length = 12, nullable = false)
    @NotBlank(message = "El número de documento del administrador es obligatorio")
    private String numeroDocumentoAdmin;

    @Column(name = "dia_semana", length = 10, nullable = false)
    @NotBlank(message = "El día de la semana es obligatorio")
    @Pattern(regexp = "^(LUNES|MARTES|MIERCOLES|JUEVES|VIERNES|SABADO|DOMINGO)$",
             message = "El día debe ser un día válido de la semana")
    private String diaSemana;

    @Column(name = "hora_inicio", nullable = false)
    @NotNull(message = "La hora de inicio es obligatoria")
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    @NotNull(message = "La hora de fin es obligatoria")
    private LocalTime horaFin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "numero_documento_doctor", insertable = false, updatable = false)
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "numero_documento_admin", insertable = false, updatable = false)
    private Administrador administrador;
}
