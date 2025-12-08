package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@Table(name = "login")
public class Login {

    @Id
    @Column(name = "numero_documento", length = 12)
    @NotBlank(message = "El número de documento es obligatorio")
    private String numeroDocumento;

    @Column(name = "contrasena", length = 60, nullable = false)
    @NotBlank(message = "La contraseña es obligatoria")
    // TEMPORALMENTE DESHABILITADO PARA DEBUGGING
    // @Size(min = 60, max = 60, message = "La contraseña debe estar hasheada con BCrypt")
    private String contrasena;

    @Column(name = "id_rol", nullable = false)
    @NotNull(message = "El rol es obligatorio")
    private Integer idRol;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rol", insertable = false, updatable = false)
    private Rol rol;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "numero_documento", insertable = false, updatable = false)
    private Persona persona;
}
