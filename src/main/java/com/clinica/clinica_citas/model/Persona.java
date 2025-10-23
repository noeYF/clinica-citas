package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "persona")
public class Persona {

    @Id
    @Column(name = "numero_documento", length = 12)
    private String numeroDocumento;

    @Column(name = "tipo_documento", length = 3, nullable = false)
    private String tipoDocumento;

    @Column(name = "nombre", length = 25, nullable = false)
    private String nombre;

    @Column(name = "apellido", length = 25, nullable = false)
    private String apellido;

    @Column(name = "celular", length = 9)
    private String celular;

    @Column(name = "direccion", length = 70)
    private String direccion;

    @Column(name = "correo", length = 30)
    private String correo;
}
