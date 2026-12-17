package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.Usuario;

import java.time.LocalDateTime;

/** Datos de salida de un usuario. Nunca incluye la contraseña ni su hash. */
public record UsuarioResponse(
        Integer idUsuario,
        String nombre,
        String username,
        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime ultimoAcceso,
        Integer idRol,
        String nombreRol) {

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(u.getIdUsuario(), u.getNombre(), u.getUsername(), u.getActivo(),
                u.getFechaCreacion(), u.getUltimoAcceso(), u.getRol().getIdRol(), u.getRol().getNombre());
    }
}
