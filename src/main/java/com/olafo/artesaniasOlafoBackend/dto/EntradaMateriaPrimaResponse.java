package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.EntradaMateriaPrima;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de salida de una entrada de materia prima.
 * stockActualMaterial es el stock de la materia prima en el momento de la
 * consulta
 * (tras registrar la entrada, ya incluye la cantidad recibida).
 */
public record EntradaMateriaPrimaResponse(
        Integer idMovimiento,
        String tipo,
        Integer idMateriaPrima,
        String nombreMateriaPrima,
        String unidadMedida,
        Integer idProveedor,
        String nombreProveedor,
        BigDecimal cantidad,
        LocalDate fecha,
        String responsable,
        String observaciones,
        Integer idUsuario,
        BigDecimal stockActualMaterial) {

    /** Convierte la entidad en su representación de respuesta. */
    public static EntradaMateriaPrimaResponse desde(EntradaMateriaPrima e) {
        return new EntradaMateriaPrimaResponse(
                e.getIdMovimiento(),
                "ENTRADA_MP",
                e.getMateriaPrima().getIdMaterial(),
                e.getMateriaPrima().getNombre(),
                e.getMateriaPrima().getUnidadMedida(),
                e.getProveedor().getIdProveedor(),
                e.getProveedor().getNombre(),
                e.getCantidad(),
                e.getFecha(),
                e.getResponsable(),
                e.getObservaciones(),
                e.getUsuario().getIdUsuario(),
                e.getMateriaPrima().getStockActual());
    }
}
