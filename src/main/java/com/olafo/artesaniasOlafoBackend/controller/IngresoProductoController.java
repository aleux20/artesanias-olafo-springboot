package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.IngresoProductoRequest;
import com.olafo.artesaniasOlafoBackend.dto.IngresoProductoResponse;
import com.olafo.artesaniasOlafoBackend.service.IngresoProductoService;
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
 * Endpoints REST del módulo Ingreso de producto terminado.
 * Base: http://localhost:8080/api/ingresos-producto
 * Los ingresos son un historial: se registran y se consultan, pero no se editan
 * ni se eliminan.
 */
@RestController
@RequestMapping("/api/ingresos-producto")
public class IngresoProductoController {
    private final IngresoProductoService servicio;

    public IngresoProductoController(IngresoProductoService servicio) {
        this.servicio = servicio;
    }

    /**
     * GET /api/ingresos-producto : lista ingresos.
     * Filtros opcionales: ?idProducto=1, ?desde=2026-12-01 y ?hasta=2026-12-31
     */
    @GetMapping
    public List<IngresoProductoResponse> listar(
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return servicio.listar(idProducto, desde, hasta);
    }

    /** GET /api/ingresos-producto/{id} : consulta un ingreso. */
    @GetMapping("/{id}")
    public IngresoProductoResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    /**
     * POST /api/ingresos-producto : registra un ingreso y suma el stock (201
     * Created).
     */
    @PostMapping
    public ResponseEntity<IngresoProductoResponse> registrar(@Valid @RequestBody IngresoProductoRequest datos) {
        IngresoProductoResponse creado = servicio.registrar(datos);
        return ResponseEntity
                .created(URI.create("/api/ingresos-producto/" + creado.idMovimiento()))
                .body(creado);
    }
}
