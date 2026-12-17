package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.RolPermiso;

import java.time.LocalDateTime;

/** Permiso asignado a un rol, con la fecha en que se asignó. */
public record AsignacionPermisoResponse(
        Integer idPermiso,
        String nombre,
        String descripcion,
        LocalDateTime fechaAsignacion) {

    public static AsignacionPermisoResponse desde(RolPermiso a) {
        return new AsignacionPermisoResponse(a.getPermiso().getIdPermiso(), a.getPermiso().getNombre(),
                a.getPermiso().getDescripcion(), a.getFechaAsignacion());
    }
}
