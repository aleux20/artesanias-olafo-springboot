package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.IngresoProductoRequest;
import com.olafo.artesaniasOlafoBackend.dto.IngresoProductoResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato del módulo Ingreso de producto terminado (RF-06).
 * Un ingreso es un movimiento de inventario: una vez registrado no se edita ni
 * se elimina,
 * porque su historial respalda el stock (las correcciones se hacen con un
 * ajuste de inventario).
 */
public interface IngresoProductoService {
    /**
     * Registra un ingreso y suma la cantidad al stock del producto, en una sola
     * transacción.
     */
    IngresoProductoResponse registrar(IngresoProductoRequest datos);

    /** Consulta un ingreso por su id (404 si no existe). */
    IngresoProductoResponse obtener(Integer id);

    /**
     * Lista ingresos con filtros opcionales, del más reciente al más antiguo.
     *
     * @param idProducto si no es null, solo ingresos de ese producto
     * @param desde      si no es null, fecha mínima (incluida)
     * @param hasta      si no es null, fecha máxima (incluida)
     */
    List<IngresoProductoResponse> listar(Integer idProducto, LocalDate desde, LocalDate hasta);
}
