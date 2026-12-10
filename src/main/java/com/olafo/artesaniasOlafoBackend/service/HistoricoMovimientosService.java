package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.HistoricoMovimientoResponse;
import com.olafo.artesaniasOlafoBackend.enums.TipoMovimiento;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato de consulta del histórico de entradas, salidas y ajustes (RF-11).
 * Solo lectura.
 */
public interface HistoricoMovimientosService {

    /**
     * Lista los movimientos de más reciente a más antiguo.
     *
     * @param tipo       si no es null, solo ese tipo de movimiento
     * @param idMaterial si no es null, solo movimientos de esa materia prima
     * @param idProducto si no es null, solo movimientos de ese producto
     * @param desde      fecha mínima (incluida), opcional
     * @param hasta      fecha máxima (incluida), opcional
     */
    List<HistoricoMovimientoResponse> listar(TipoMovimiento tipo, Integer idMaterial, Integer idProducto,
            LocalDate desde, LocalDate hasta);
}
