package com.olafo.artesaniasOlafoBackend.dto;

import com.olafo.artesaniasOlafoBackend.model.ConteoFisico;
import com.olafo.artesaniasOlafoBackend.enums.EstadoConteo;

import java.time.LocalDate;
import java.util.List;

/**
 * Conteo con sus líneas y la cantidad de ítems con diferencia entre sistema y
 * conteo.
 */
public record ConteoFisicoResponse(
        Integer idConteo,
        LocalDate fecha,
        EstadoConteo estado,
        int totalItems,
        long itemsConDiferencia,
        List<ConteoDetalleResponse> detalles) {

    public static ConteoFisicoResponse desde(ConteoFisico c) {
        List<ConteoDetalleResponse> lineas = c.getDetalles().stream().map(ConteoDetalleResponse::desde).toList();
        long conDiferencia = lineas.stream().filter(l -> l.diferencia().signum() != 0).count();
        return new ConteoFisicoResponse(c.getIdConteo(), c.getFecha(), c.getEstado(),
                lineas.size(), conDiferencia, lineas);
    }
}
