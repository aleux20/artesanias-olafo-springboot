package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.Rol;
import com.olafo.artesaniasOlafoBackend.model.RolPermiso;

import java.util.Comparator;
import java.util.List;

/**
 * Datos de salida de un rol con sus permisos asignados (ordenados por nombre).
 */
public record RolResponse(Integer idRol, String nombre, String descripcion,
        List<AsignacionPermisoResponse> permisos) {

    public static RolResponse desde(Rol r) {
        List<AsignacionPermisoResponse> permisos = r.getAsignaciones().stream()
                .sorted(Comparator.comparing((RolPermiso a) -> a.getPermiso().getNombre()))
                .map(AsignacionPermisoResponse::desde)
                .toList();
        return new RolResponse(r.getIdRol(), r.getNombre(), r.getDescripcion(), permisos);
    }
}
