package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.CambiarPasswordRequest;
import com.olafo.artesaniasOlafoBackend.dto.UsuarioActualizarRequest;
import com.olafo.artesaniasOlafoBackend.dto.UsuarioCrearRequest;
import com.olafo.artesaniasOlafoBackend.dto.UsuarioResponse;

import java.util.List;

/**
 * Contrato del módulo Usuario (RF-18), sin autenticación por ahora.
 * Los usuarios no se borran (respaldan los movimientos): se inactivan.
 */
public interface UsuarioService {
    UsuarioResponse crear(UsuarioCrearRequest datos);

    UsuarioResponse obtener(Integer id);

    /** Lista usuarios; filtros opcionales por rol y por estado (soloActivos). */
    List<UsuarioResponse> listar(Integer idRol, boolean soloActivos);

    UsuarioResponse actualizar(Integer id, UsuarioActualizarRequest datos);

    void cambiarPassword(Integer id, CambiarPasswordRequest datos);

    /** Inactiva al usuario (eliminación lógica). */
    void inactivar(Integer id);

    UsuarioResponse reactivar(Integer id);
}
