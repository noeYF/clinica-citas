package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "administrador")
public class Administrador {

    @Id
    @Column(name = "numero_documento", length = 12)
    @NotBlank(message = "El número de documento es obligatorio")
    private String numeroDocumento;

    @Column(name = "fecha_contratacion")
    @PastOrPresent(message = "La fecha de contratación no puede ser futura")
    private LocalDate fechaContratacion;

    @Column(name = "nivel_acceso", length = 20)
    @Size(max = 20, message = "El nivel de acceso no puede exceder 20 caracteres")
    private String nivelAcceso;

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
