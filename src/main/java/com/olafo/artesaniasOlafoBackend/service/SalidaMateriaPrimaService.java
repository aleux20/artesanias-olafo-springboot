package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.SalidaMateriaPrimaRequest;
import com.olafo.artesaniasOlafoBackend.dto.SalidaMateriaPrimaResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Contrato del módulo Salida de materia prima (RF-02).
 * Una salida es un movimiento de inventario: una vez registrada no se edita ni
 * se elimina,
 * porque su historial respalda el stock (las correcciones se hacen con un
 * ajuste de inventario).
 */
public interface SalidaMateriaPrimaService {
    /**
     * Registra una salida y descuenta la cantidad del stock de la materia prima, en
     * una sola
     * transacción. Falla si no hay stock suficiente.
     */
    SalidaMateriaPrimaResponse registrar(SalidaMateriaPrimaRequest datos);

    /** Consulta una salida por su id (404 si no existe). */
    SalidaMateriaPrimaResponse obtener(Integer id);

    /**
     * Lista salidas con filtros opcionales, de la más reciente a la más antigua.
     *
     * @param idMateriaPrima si no es null, solo salidas de esa materia prima
     * @param desde          si no es null, fecha mínima (incluida)
     * @param hasta          si no es null, fecha máxima (incluida)
     */
    List<SalidaMateriaPrimaResponse> listar(Integer idMateriaPrima, LocalDate desde, LocalDate hasta);
}
