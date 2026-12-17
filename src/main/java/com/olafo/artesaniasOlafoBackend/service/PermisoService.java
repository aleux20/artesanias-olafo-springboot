package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.PermisoRequest;
import com.olafo.artesaniasOlafoBackend.dto.PermisoResponse;

import java.util.List;

/** Contrato del módulo Permiso (RF-20). */
public interface PermisoService {
    PermisoResponse crear(PermisoRequest datos);

    PermisoResponse obtener(Integer id);

    List<PermisoResponse> listar();

    PermisoResponse actualizar(Integer id, PermisoRequest datos);

    /** Elimina el permiso; falla (409) si algún rol lo tiene asignado. */
    void eliminar(Integer id);
}
