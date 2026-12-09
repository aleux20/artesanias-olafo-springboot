package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.SalidaProductoRequest;
import com.olafo.artesaniasOlafoBackend.dto.SalidaProductoResponse;
import com.olafo.artesaniasOlafoBackend.service.SalidaProductoService;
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
 * Endpoints REST del módulo Salida de producto terminado (por venta).
 * Base: http://localhost:8080/api/salidas-producto
 * Las salidas son un historial: se registran y se consultan, pero no se editan
 * ni se eliminan.
 */
@RestController
@RequestMapping("/api/salidas-producto")
public class SalidaProductoController {
    private final SalidaProductoService servicio;

    public SalidaProductoController(SalidaProductoService servicio) {
        this.servicio = servicio;
    }

    /**
     * GET /api/salidas-producto : lista salidas.
     * Filtros opcionales: ?idProducto=1, ?desde=2026-12-01 y ?hasta=2026-12-31
     */
    @GetMapping
    public List<SalidaProductoResponse> listar(
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return servicio.listar(idProducto, desde, hasta);
    }

    /** GET /api/salidas-producto/{id} : consulta una salida. */
    @GetMapping("/{id}")
    public SalidaProductoResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    /**
     * POST /api/salidas-producto : registra una salida y descuenta el stock (201
     * Created).
     */
    @PostMapping
    public ResponseEntity<SalidaProductoResponse> registrar(@Valid @RequestBody SalidaProductoRequest datos) {
        SalidaProductoResponse creada = servicio.registrar(datos);
        return ResponseEntity
                .created(URI.create("/api/salidas-producto/" + creada.idMovimiento()))
                .body(creada);
    }
}
