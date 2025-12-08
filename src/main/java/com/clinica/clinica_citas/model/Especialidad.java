package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@Table(name = "especialidad")
public class Especialidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_especialidad")
    private Integer idEspecialidad;

    @Column(name = "nombre_especialidad", nullable = false, length = 50, unique = true)
    @NotBlank(message = "El nombre de la especialidad es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de la especialidad debe tener entre 3 y 50 caracteres")
    private String nombreEspecialidad;
}
