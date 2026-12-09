package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.SalidaMateriaPrima;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Datos de salida de una salida de materia prima.
 * stockActualMaterial es el stock de la materia prima en el momento de la
 * consulta
 * (tras registrar la salida, ya descuenta la cantidad retirada) y
 * alertaStockMinimo indica
 * si ese stock alcanzó o está por debajo del mínimo (RF-05).
 */
public record SalidaMateriaPrimaResponse(
        Integer idMovimiento,
        String tipo,
        Integer idMateriaPrima,
        String nombreMateriaPrima,
        String unidadMedida,
        BigDecimal cantidad,
        LocalDate fecha,
        String motivo,
        String solicitante,
        String observaciones,
        Integer idUsuario,
        BigDecimal stockActualMaterial,
        boolean alertaStockMinimo) {

    /** Convierte la entidad en su representación de respuesta. */
    public static SalidaMateriaPrimaResponse desde(SalidaMateriaPrima s) {
        return new SalidaMateriaPrimaResponse(
                s.getIdMovimiento(),
                "SALIDA_MP",
                s.getMateriaPrima().getIdMaterial(),
                s.getMateriaPrima().getNombre(),
                s.getMateriaPrima().getUnidadMedida(),
                s.getCantidad(),
                s.getFecha(),
                s.getMotivo(),
                s.getSolicitante(),
                s.getObservaciones(),
                s.getUsuario().getIdUsuario(),
                s.getMateriaPrima().getStockActual(),
                s.getMateriaPrima().stockBajoMinimo());
    }
}
