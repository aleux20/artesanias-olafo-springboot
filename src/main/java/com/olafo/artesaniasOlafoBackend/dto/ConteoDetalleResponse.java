package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.ConteoFisicoDetalle;
import com.olafo.artesaniasOlafoBackend.enums.TipoItem;

import java.math.BigDecimal;

/**
 * Línea de un conteo. diferencia = cantidadContada - cantidadSistema (negativa
 * = faltante).
 */
public record ConteoDetalleResponse(
        Integer idDetalle,
        TipoItem tipoItem,
        Integer idItem,
        String nombreItem,
        BigDecimal cantidadSistema,
        BigDecimal cantidadContada,
        BigDecimal diferencia) {

    public static ConteoDetalleResponse desde(ConteoFisicoDetalle d) {
        return new ConteoDetalleResponse(d.getIdDetalle(), d.getTipoItem(), d.getIdItem(), d.getNombreItem(),
                d.getCantidadSistema(), d.getCantidadContada(),
                d.getCantidadContada().subtract(d.getCantidadSistema()));
    }
}
