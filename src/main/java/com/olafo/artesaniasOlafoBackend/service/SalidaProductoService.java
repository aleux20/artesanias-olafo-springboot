package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.SalidaProductoRequest;
import com.olafo.artesaniasOlafoBackend.dto.SalidaProductoResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato del módulo Salida de producto terminado por venta (RF-07).
 * Una salida es un movimiento de inventario: una vez registrada no se edita ni
 * se elimina,
 * porque su historial respalda el stock (las correcciones se hacen con un
 * ajuste de inventario).
 */
public interface SalidaProductoService {
    /**
     * Registra una salida y descuenta la cantidad del stock del producto, en una
     * sola
     * transacción. Falla si no hay stock suficiente.
     */
    SalidaProductoResponse registrar(SalidaProductoRequest datos);

    /** Consulta una salida por su id (404 si no existe). */
    SalidaProductoResponse obtener(Integer id);

    /**
     * Lista salidas con filtros opcionales, de la más reciente a la más antigua.
     *
     * @param idProducto si no es null, solo salidas de ese producto
     * @param desde      si no es null, fecha mínima (incluida)
     * @param hasta      si no es null, fecha máxima (incluida)
     */
    List<SalidaProductoResponse> listar(Integer idProducto, LocalDate desde, LocalDate hasta);
}
