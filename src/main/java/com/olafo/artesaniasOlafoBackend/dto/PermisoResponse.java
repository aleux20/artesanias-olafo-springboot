package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.Permiso;

/** Datos de salida de un permiso. */
public record PermisoResponse(Integer idPermiso, String nombre, String descripcion) {
    public static PermisoResponse desde(Permiso p) {
        return new PermisoResponse(p.getIdPermiso(), p.getNombre(), p.getDescripcion());
    }
}
