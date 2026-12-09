package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.IngresoProducto;

import java.time.LocalDate;

/**
 * Datos de salida de un ingreso de producto terminado.
 * stockActualProducto es el stock del producto en el momento de la consulta
 * (tras registrar el ingreso, ya incluye la cantidad recibida).
 */
public record IngresoProductoResponse(
        Integer idMovimiento,
        String tipo,
        Integer idProducto,
        String nombreProducto,
        Integer cantidad,
        LocalDate fecha,
        String artesanoResponsable,
        String observaciones,
        Integer idUsuario,
        Integer stockActualProducto) {

    /** Convierte la entidad en su representación de respuesta. */
    public static IngresoProductoResponse desde(IngresoProducto i) {
        return new IngresoProductoResponse(
                i.getIdMovimiento(),
                "INGRESO_PT",
                i.getProducto().getIdProducto(),
                i.getProducto().getNombre(),
                i.getCantidad().intValue(),
                i.getFecha(),
                i.getArtesanoResponsable(),
                i.getObservaciones(),
                i.getUsuario().getIdUsuario(),
                i.getProducto().getStockActual());
    }
}
