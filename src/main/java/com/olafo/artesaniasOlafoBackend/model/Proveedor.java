package com.olafo.artesaniasOlafoBackend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa un proveedor de materias primas.
 * Corresponde a la tabla proveedor del modelo relacional y a la clase
 * Proveedor del diagrama de clases.
 */
@Entity
@Table(name = "proveedor")
@Getter
@Setter
@NoArgsConstructor
public class Proveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_proveedor")
    private Integer idProveedor;

    @NotBlank(message = "El nombre del proveedor es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
    @Column(name = "telefono", length = 20)
    private String telefono;

    @Size(max = 150, message = "La dirección no puede superar los 150 caracteres")
    @Column(name = "direccion", length = 150)
    private String direccion;

    @Size(max = 100, message = "La persona de contacto no puede superar los 100 caracteres")
    @Column(name = "persona_contacto", length = 100)
    private String personaContacto;
}
