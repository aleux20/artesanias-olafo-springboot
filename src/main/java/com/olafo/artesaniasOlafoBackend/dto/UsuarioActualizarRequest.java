package com.olafo.artesaniasOlafoBackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos editables de un usuario (el nombre de usuario no cambia). */
public record UsuarioActualizarRequest(
                @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre no puede superar 100 caracteres") String nombre,

                @NotNull(message = "El rol es obligatorio") Integer idRol) {
}
