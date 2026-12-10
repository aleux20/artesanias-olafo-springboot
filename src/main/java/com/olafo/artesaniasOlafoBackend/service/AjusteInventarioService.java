package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.AjusteInventarioRequest;
import com.olafo.artesaniasOlafoBackend.dto.AjusteInventarioResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato del módulo Ajuste de inventario (RF-10).
 * Un ajuste corrige manualmente el stock de un ítem y deja constancia del valor
 * anterior,
 * el nuevo, el motivo, la fecha y el responsable. No se edita ni se elimina.
 */
public interface AjusteInventarioService {
    /** Aplica el ajuste y actualiza el stock del ítem en una sola transacción. */
    AjusteInventarioResponse registrar(AjusteInventarioRequest datos);

    /** Consulta un ajuste por su id (404 si no existe). */
    AjusteInventarioResponse obtener(Integer id);

    /**
     * Lista ajustes; filtros opcionales por materia prima o producto y rango de
     * fechas.
     */
    List<AjusteInventarioResponse> listar(Integer idMaterial, Integer idProducto, LocalDate desde, LocalDate hasta);
}
