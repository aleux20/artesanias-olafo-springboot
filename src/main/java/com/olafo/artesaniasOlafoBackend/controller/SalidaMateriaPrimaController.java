package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.SalidaMateriaPrimaRequest;
import com.olafo.artesaniasOlafoBackend.dto.SalidaMateriaPrimaResponse;
import com.olafo.artesaniasOlafoBackend.service.SalidaMateriaPrimaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

/**
 * Endpoints REST del módulo Salida de materia prima.
 * Base: http://localhost:8080/api/salidas-materia-prima
 * Las salidas son un historial: se registran y se consultan, pero no se editan
 * ni se eliminan.
 */
@RestController
@RequestMapping("/api/salidas-materia-prima")
public class SalidaMateriaPrimaController {
    private final SalidaMateriaPrimaService servicio;

    public SalidaMateriaPrimaController(SalidaMateriaPrimaService servicio) {
        this.servicio = servicio;
    }

    /**
     * GET /api/salidas-materia-prima : lista salidas.
     * Filtros opcionales: ?idMateriaPrima=1, ?desde=2026-12-01 y ?hasta=2026-12-31
     */
    @GetMapping
    public List<SalidaMateriaPrimaResponse> listar(
            @RequestParam(required = false) Integer idMateriaPrima,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return servicio.listar(idMateriaPrima, desde, hasta);
    }

    /** GET /api/salidas-materia-prima/{id} : consulta una salida. */
    @GetMapping("/{id}")
    public SalidaMateriaPrimaResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    /**
     * POST /api/salidas-materia-prima : registra una salida y descuenta el stock
     * (201 Created).
     */
    @PostMapping
    public ResponseEntity<SalidaMateriaPrimaResponse> registrar(
            @Valid @RequestBody SalidaMateriaPrimaRequest datos) {
        SalidaMateriaPrimaResponse creada = servicio.registrar(datos);
        return ResponseEntity
                .created(URI.create("/api/salidas-materia-prima/" + creada.idMovimiento()))
                .body(creada);
    }
}
