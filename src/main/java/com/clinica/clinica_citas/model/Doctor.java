package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "doctor")
public class Doctor {

    @Id
    @Column(name = "numero_documento", length = 12)
    @NotBlank(message = "El número de documento es obligatorio")
    private String numeroDocumento;

    @Column(name = "id_especialidad", nullable = false)
    @NotNull(message = "La especialidad es obligatoria")
    private Integer idEspecialidad;

    @Column(name = "num_colegiatura", unique = true, length = 9)
    @Pattern(regexp = "^[0-9]{6,9}$", message = "El número de colegiatura debe tener entre 6 y 9 dígitos")
    private String numColegiatura;

    @Column(name = "fecha_contratacion")
    @PastOrPresent(message = "La fecha de contratación no puede ser futura")
    private LocalDate fechaContratacion;

    @ToString.Exclude
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(
        name = "numero_documento",
        referencedColumnName = "numero_documento",
        insertable = false,
        updatable = false
    )
    private Persona persona;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_especialidad", insertable = false, updatable = false)
    private Especialidad especialidad;
}
