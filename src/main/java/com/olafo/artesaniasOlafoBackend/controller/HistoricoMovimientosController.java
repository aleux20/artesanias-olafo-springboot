package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.HistoricoMovimientoResponse;
import com.olafo.artesaniasOlafoBackend.enums.TipoMovimiento;
import com.olafo.artesaniasOlafoBackend.service.HistoricoMovimientosService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Endpoint REST del histórico de movimientos (RF-11). Solo consulta.
 * GET http://localhost:8080/api/historial-movimientos
 * Filtros opcionales: ?tipo=ENTRADA_MP|SALIDA_MP|INGRESO_PT|SALIDA_PT|AJUSTE,
 * ?idMaterial=, ?idProducto=, ?desde=2026-12-01, ?hasta=2026-12-31
 */
@RestController
@RequestMapping("/api/historial-movimientos")
public class HistoricoMovimientosController {
    private final HistoricoMovimientosService servicio;

    public HistoricoMovimientosController(HistoricoMovimientosService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<HistoricoMovimientoResponse> listar(
            @RequestParam(required = false) TipoMovimiento tipo,
            @RequestParam(required = false) Integer idMaterial,
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return servicio.listar(tipo, idMaterial, idProducto, desde, hasta);
    }
}
