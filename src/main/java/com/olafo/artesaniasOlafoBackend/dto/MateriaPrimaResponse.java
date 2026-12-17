package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.MateriaPrima;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Datos de salida de una materia prima.
 * alertaStockMinimo es true cuando el stock alcanzó o está por debajo del
 * mínimo (RF-05).
 */
public record MateriaPrimaResponse(
        Integer idMaterial,
        String nombre,
        String descripcion,
        String unidadMedida,
        BigDecimal stockActual,
        BigDecimal stockMinimo,
        BigDecimal precioReferencial,
        Boolean activo,
        LocalDateTime fechaCreacion,
        boolean alertaStockMinimo) {

    /** Convierte la entidad en su representación de respuesta. */
    public static MateriaPrimaResponse desde(MateriaPrima m) {
        return new MateriaPrimaResponse(
                m.getIdMaterial(),
                m.getNombre(),
                m.getDescripcion(),
                m.getUnidadMedida(),
                m.getStockActual(),
                m.getStockMinimo(),
                m.getPrecioReferencial(),
                m.getActivo(),
                m.getFechaCreacion(),
                m.stockBajoMinimo());
    }
}