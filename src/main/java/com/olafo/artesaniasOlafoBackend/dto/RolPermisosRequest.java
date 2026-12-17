package com.olafo.artesaniasOlafoBackend.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Set;

/**
 * Conjunto completo de permisos que debe quedar asignado al rol (reemplaza al
 * anterior; puede ser vacío).
 */
public record RolPermisosRequest(
                @NotNull(message = "La lista de permisos es obligatoria (puede ser vacía)") Set<Integer> idsPermisos) {
}
