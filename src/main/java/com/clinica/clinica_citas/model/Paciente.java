package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "paciente")
public class Paciente {

    @Id
    @Column(name = "numero_documento", length = 12)
    private String numeroDocumento;

    @Column(name = "estado", length = 22, nullable = false)
    private String estado; // NUEVO | VIEJO | PENDIENTE_VERIFICACION

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "sexo", length = 1)
    private String sexo; // M | F

    @Column(name = "grupo_sanguineo", length = 3)
    private String grupoSanguineo;

    @ToString.Exclude
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(
        name = "numero_documento",
        referencedColumnName = "numero_documento",
        insertable = false,
        updatable = false
    )
    private Persona persona;
}
