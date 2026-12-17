package com.olafo.artesaniasOlafoBackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para crear o actualizar un permiso. */
public record PermisoRequest(
                @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "El nombre no puede superar 50 caracteres") String nombre,

                @Size(max = 200, message = "La descripción no puede superar 200 caracteres") String descripcion) {
}
