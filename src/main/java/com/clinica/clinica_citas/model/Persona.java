package com.clinica.clinica_citas.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Entity
@Table(name = "persona")
public class Persona {

    @Id
    @Column(name = "numero_documento", length = 12)
    @NotBlank(message = "El número de documento es obligatorio")
    @Pattern(regexp = "^[0-9]{8,12}$", message = "El documento debe contener solo números (8-12 dígitos)")
    private String numeroDocumento;

    @Column(name = "tipo_documento", length = 3, nullable = false)
    @NotBlank(message = "El tipo de documento es obligatorio")
    @Pattern(regexp = "^(DNI|EXT)$", message = "El tipo de documento debe ser DNI o EXT")
    private String tipoDocumento;

    @Column(name = "nombre", length = 25, nullable = false)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 25, message = "El nombre debe tener entre 2 y 25 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$", message = "El nombre solo puede contener letras")
    private String nombre;

    @Column(name = "apellido", length = 25, nullable = false)
    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 25, message = "El apellido debe tener entre 2 y 25 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$", message = "El apellido solo puede contener letras")
    private String apellido;

    @Column(name = "celular", length = 9)
    @Pattern(regexp = "^[0-9]{9}$", message = "El celular debe tener exactamente 9 dígitos")
    private String celular;

    @Column(name = "direccion", length = 70)
    @Size(max = 70, message = "La dirección no puede exceder 70 caracteres")
    private String direccion;

    @Column(name = "correo", length = 50)
    @Email(message = "El correo electrónico no es válido")
    @Size(max = 50, message = "El correo no puede exceder 50 caracteres")
    private String correo;
}
