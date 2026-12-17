package com.olafo.artesaniasOlafoBackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos de entrada para crear o actualizar un proveedor.
 * Solo el nombre es obligatorio (la columna nombre es NOT NULL en la base de
 * datos).
 */
public record ProveedorRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre no puede superar 100 caracteres") String nombre,

        @Size(max = 20, message = "El teléfono no puede superar 20 caracteres") @Pattern(regexp = "^[0-9+()\\-\\s]*$", message = "El teléfono solo admite números, espacios y los símbolos + - ( )") String telefono,

        @Size(max = 150, message = "La dirección no puede superar 150 caracteres") String direccion,

        @Size(max = 100, message = "La persona de contacto no puede superar 100 caracteres") String personaContacto) {
}
