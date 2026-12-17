package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.AsignacionPermisoResponse;
import com.olafo.artesaniasOlafoBackend.dto.RolPermisosRequest;
import com.olafo.artesaniasOlafoBackend.dto.RolRequest;
import com.olafo.artesaniasOlafoBackend.dto.RolResponse;

import java.util.List;

/**
 * Contrato del módulo Rol (RF-19) y de la asignación de permisos a roles
 * (RF-20).
 */
public interface RolService {
    RolResponse crear(RolRequest datos);

    RolResponse obtener(Integer id);

    List<RolResponse> listar();

    RolResponse actualizar(Integer id, RolRequest datos);

    /** Elimina el rol; falla (409) si algún usuario lo tiene. */
    void eliminar(Integer id);

    /**
     * Reemplaza los permisos del rol por el conjunto indicado (404 si algún permiso
     * no existe).
     */
    RolResponse asignarPermisos(Integer id, RolPermisosRequest datos);

    /**
     * Permisos asignados a un rol, con su fecha de asignación (404 si el rol no
     * existe).
     */
    List<AsignacionPermisoResponse> consultarPermisosPorRol(Integer idRol);

    /**
     * Asigna un permiso al rol (409 si ya lo tiene; 404 si el rol o el permiso no
     * existen).
     */
    RolResponse asignarPermiso(Integer idRol, Integer idPermiso);

    /**
     * Quita un permiso del rol (404 si el rol no existe o no lo tiene asignado).
     */
    RolResponse revocarPermiso(Integer idRol, Integer idPermiso);
}
