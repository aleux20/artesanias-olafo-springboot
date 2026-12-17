package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.EntradaMateriaPrimaRequest;
import com.olafo.artesaniasOlafoBackend.dto.EntradaMateriaPrimaResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato del módulo Entrada de materia prima (RF-01).
 * Una entrada es un movimiento de inventario: una vez registrada no se edita ni
 * se elimina,
 * porque su historial respalda el stock (las correcciones se hacen con un
 * ajuste de inventario).
 */
public interface EntradaMateriaPrimaService {
    /**
     * Registra una entrada y suma la cantidad al stock de la materia prima, en una
     * sola transacción.
     */
    EntradaMateriaPrimaResponse registrar(EntradaMateriaPrimaRequest datos);

    /** Consulta una entrada por su id (404 si no existe). */
    EntradaMateriaPrimaResponse obtener(Integer id);

    /**
     * Lista entradas con filtros opcionales, de la más reciente a la más antigua.
     *
     * @param idMateriaPrima si no es null, solo entradas de esa materia prima
     * @param idProveedor    si no es null, solo entradas de ese proveedor
     * @param desde          si no es null, fecha mínima (incluida)
     * @param hasta          si no es null, fecha máxima (incluida)
     */
    List<EntradaMateriaPrimaResponse> listar(Integer idMateriaPrima, Integer idProveedor,
            LocalDate desde, LocalDate hasta);
}
