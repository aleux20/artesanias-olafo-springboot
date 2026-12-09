package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.SalidaProducto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de salida de una salida de producto terminado.
 * stockActualProducto es el stock del producto en el momento de la consulta
 * (tras registrar la salida, ya descuenta la cantidad vendida). valorTotal es
 * cantidad por el precio de venta vigente del producto (informativo; no se
 * guarda).
 */
public record SalidaProductoResponse(
        Integer idMovimiento,
        String tipo,
        Integer idProducto,
        String nombreProducto,
        Integer cantidad,
        LocalDate fecha,
        String vendedorResponsable,
        String observaciones,
        Integer idUsuario,
        Integer stockActualProducto,
        BigDecimal valorTotal) {

    /** Convierte la entidad en su representación de respuesta. */
    public static SalidaProductoResponse desde(SalidaProducto s) {
        return new SalidaProductoResponse(
                s.getIdMovimiento(),
                "SALIDA_PT",
                s.getProducto().getIdProducto(),
                s.getProducto().getNombre(),
                s.getCantidad().intValue(),
                s.getFecha(),
                s.getVendedorResponsable(),
                s.getObservaciones(),
                s.getUsuario().getIdUsuario(),
                s.getProducto().getStockActual(),
                s.getProducto().getPrecioVenta().multiply(s.getCantidad()));
    }
}
