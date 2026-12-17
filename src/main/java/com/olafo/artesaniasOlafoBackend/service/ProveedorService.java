package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.ProveedorRequest;
import com.olafo.artesaniasOlafoBackend.dto.ProveedorResponse;

import java.util.List;

/**
 * Contrato del módulo Proveedor.
 * Define las operaciones de negocio disponibles; la lógica está en
 * ProveedorServiceImpl.
 */
public interface ProveedorService {
    /**
     * Lista proveedores ordenados por nombre.
     *
     * @param nombre si no es null ni vacío, solo proveedores cuyo nombre contenga
     *               el texto
     */
    List<ProveedorResponse> listar(String nombre);

    /** Consulta un proveedor por su id (404 si no existe). */
    ProveedorResponse obtener(Integer id);

    /** Registra un proveedor nuevo. */
    ProveedorResponse crear(ProveedorRequest datos);

    /** Actualiza los datos de un proveedor existente. */
    ProveedorResponse actualizar(Integer id, ProveedorRequest datos);

    /**
     * Elimina un proveedor, siempre que no tenga entradas de materia prima
     * asociadas.
     */
    void eliminar(Integer id);
}
