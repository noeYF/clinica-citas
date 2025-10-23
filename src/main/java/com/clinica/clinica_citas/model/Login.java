package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "login")
public class Login {

    @Id
    @Column(name = "numero_documento", length = 12)
    private String numeroDocumento;

    @Column(name = "contrasena", length = 60, nullable = false)
    private String contrasena;

    @Column(name = "id_rol", nullable = false)
    private Integer idRol;

    @ManyToOne
    @JoinColumn(name = "id_rol", insertable = false, updatable = false)
    private Rol rol;
}


