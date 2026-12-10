package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.AjusteInventarioRequest;
import com.olafo.artesaniasOlafoBackend.dto.AjusteInventarioResponse;
import com.olafo.artesaniasOlafoBackend.service.AjusteInventarioService;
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
 * Endpoints REST del módulo Ajuste de inventario (RF-10).
 * Base: http://localhost:8080/api/ajustes-inventario
 */
@RestController
@RequestMapping("/api/ajustes-inventario")
public class AjusteInventarioController {

    private final AjusteInventarioService servicio;

    public AjusteInventarioController(AjusteInventarioService servicio) {
        this.servicio = servicio;
    }

    /** GET : filtros opcionales ?idMaterial=, ?idProducto=, ?desde=, ?hasta= */
    @GetMapping
    public List<AjusteInventarioResponse> listar(
            @RequestParam(required = false) Integer idMaterial,
            @RequestParam(required = false) Integer idProducto,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return servicio.listar(idMaterial, idProducto, desde, hasta);
    }

    @GetMapping("/{id}")
    public AjusteInventarioResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    /** POST : aplica el ajuste y actualiza el stock (201 Created). */
    @PostMapping
    public ResponseEntity<AjusteInventarioResponse> registrar(@Valid @RequestBody AjusteInventarioRequest datos) {
        AjusteInventarioResponse creado = servicio.registrar(datos);
        return ResponseEntity.created(URI.create("/api/ajustes-inventario/" + creado.idAjuste())).body(creado);
    }
}
