package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.MateriaPrimaRequest;
import com.olafo.artesaniasOlafoBackend.dto.MateriaPrimaResponse;

import java.util.List;

/**
 * Contrato del módulo Materia prima.
 * Define las operaciones de negocio disponibles; la lógica está en
 * MateriaPrimaServiceImpl.
 */
public interface MateriaPrimaService {
    /**
     * Lista materias primas con filtros opcionales.
     *
     * @param nombre      si no es null ni vacío, nombres que contengan el texto
     *                    (RF-03)
     * @param soloActivas si es true, omite las inactivas
     * @param bajoMinimo  si es true, solo las que están en o bajo el stock mínimo
     *                    (RF-05)
     */
    List<MateriaPrimaResponse> listar(String nombre, boolean soloActivas, boolean bajoMinimo);

    /** Consulta una materia prima por su id (404 si no existe). */
    MateriaPrimaResponse obtener(Integer id);

    /**
     * Registra una materia prima nueva (queda activa; stock actual 0 si no se
     * envía).
     */
    MateriaPrimaResponse crear(MateriaPrimaRequest datos);

    /** Actualiza los datos de una materia prima existente. */
    MateriaPrimaResponse actualizar(Integer id, MateriaPrimaRequest datos);

    /** Eliminación lógica: marca la materia prima como inactiva (activo = 0). */
    void inactivar(Integer id);

    /** Reactiva una materia prima previamente inactivada. */
    MateriaPrimaResponse reactivar(Integer id);
}
