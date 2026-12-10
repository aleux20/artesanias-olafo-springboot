package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.ConteoDetalleRequest;
import com.olafo.artesaniasOlafoBackend.dto.ConteoFisicoRequest;
import com.olafo.artesaniasOlafoBackend.dto.ConteoFisicoResponse;
import com.olafo.artesaniasOlafoBackend.enums.EstadoConteo;

import java.util.List;

/**
 * Contrato del módulo Conteo físico (RF-12 y RF-13).
 * Flujo: PENDIENTE (recién creado) → EN_PROCESO (al registrar el primer ítem) →
 * FINALIZADO.
 * El conteo no modifica el stock: las diferencias se corrigen con ajustes de
 * inventario (RF-10).
 */
public interface ConteoFisicoService {
    ConteoFisicoResponse crear(ConteoFisicoRequest datos);

    ConteoFisicoResponse obtener(Integer id);

    List<ConteoFisicoResponse> listar(EstadoConteo estado);

    /**
     * Registra la cantidad contada de un ítem y guarda el stock del sistema en ese
     * momento.
     */
    ConteoFisicoResponse agregarDetalle(Integer idConteo, ConteoDetalleRequest datos);

    /** Quita una línea de un conteo que aún no está finalizado. */
    ConteoFisicoResponse eliminarDetalle(Integer idConteo, Integer idDetalle);

    /**
     * Cierra el conteo (debe tener al menos un ítem). Un conteo finalizado ya no
     * cambia.
     */
    ConteoFisicoResponse finalizar(Integer idConteo);
}
