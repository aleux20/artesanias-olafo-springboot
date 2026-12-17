package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.EntradaMateriaPrimaRequest;
import com.olafo.artesaniasOlafoBackend.dto.EntradaMateriaPrimaResponse;
import com.olafo.artesaniasOlafoBackend.service.EntradaMateriaPrimaService;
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
 * Endpoints REST del módulo Entrada de materia prima.
 * Base: http://localhost:8080/api/entradas-materia-prima
 * Las entradas son un historial: se registran y se consultan, pero no se editan
 * ni se eliminan.
 */
@RestController
@RequestMapping("/api/entradas-materia-prima")
public class EntradaMateriaPrimaController {

    private final EntradaMateriaPrimaService servicio;

    public EntradaMateriaPrimaController(EntradaMateriaPrimaService servicio) {
        this.servicio = servicio;
    }

    /**
     * GET /api/entradas-materia-prima : lista entradas.
     * Filtros opcionales: ?idMateriaPrima=1, ?idProveedor=2, ?desde=2026-12-01 y
     * ?hasta=2026-12-31
     */
    @GetMapping
    public List<EntradaMateriaPrimaResponse> listar(
            @RequestParam(required = false) Integer idMateriaPrima,
            @RequestParam(required = false) Integer idProveedor,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return servicio.listar(idMateriaPrima, idProveedor, desde, hasta);
    }

    /** GET /api/entradas-materia-prima/{id} : consulta una entrada. */
    @GetMapping("/{id}")
    public EntradaMateriaPrimaResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    /**
     * POST /api/entradas-materia-prima : registra una entrada y actualiza el stock
     * (201 Created).
     */
    @PostMapping
    public ResponseEntity<EntradaMateriaPrimaResponse> registrar(
            @Valid @RequestBody EntradaMateriaPrimaRequest datos) {
        EntradaMateriaPrimaResponse creada = servicio.registrar(datos);
        return ResponseEntity
                .created(URI.create("/api/entradas-materia-prima/" + creada.idMovimiento()))
                .body(creada);
    }
}
