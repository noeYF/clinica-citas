package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "paciente")
public class Paciente {

    @Id
    @Column(name = "numero_documento", length = 12)
    @NotBlank(message = "El número de documento es obligatorio")
    private String numeroDocumento;

    @Column(name = "estado", length = 25, nullable = false)
    @NotBlank(message = "El estado es obligatorio")
    @Pattern(regexp = "^(NUEVO|VIEJO|PENDIENTE_VERIFICACION)$",
             message = "El estado debe ser NUEVO, VIEJO o PENDIENTE_VERIFICACION")
    private String estado;

    @Column(name = "fecha_nacimiento")
    @Past(message = "La fecha de nacimiento debe ser una fecha pasada")
    private LocalDate fechaNacimiento;

    @Column(name = "sexo", length = 1)
    @Pattern(regexp = "^[MF]$", message = "El sexo debe ser M o F")
    private String sexo;

    @Column(name = "grupo_sanguineo", length = 3)
    @Pattern(regexp = "^(A|B|AB|O)[+-]$", message = "El grupo sanguíneo debe ser válido (A+, A-, B+, B-, AB+, AB-, O+, O-)")
    private String grupoSanguineo;

    @ToString.Exclude
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(
        name = "numero_documento",
        referencedColumnName = "numero_documento",
        insertable = false,
        updatable = false
    )
    private Persona persona;
}
