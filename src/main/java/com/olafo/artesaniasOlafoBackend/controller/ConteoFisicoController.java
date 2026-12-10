package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.ConteoDetalleRequest;
import com.olafo.artesaniasOlafoBackend.dto.ConteoFisicoRequest;
import com.olafo.artesaniasOlafoBackend.dto.ConteoFisicoResponse;
import com.olafo.artesaniasOlafoBackend.enums.EstadoConteo;
import com.olafo.artesaniasOlafoBackend.service.ConteoFisicoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints REST del módulo Conteo físico (RF-12, RF-13).
 * Base: http://localhost:8080/api/conteos-fisicos
 */
@RestController
@RequestMapping("/api/conteos-fisicos")
public class ConteoFisicoController {
    private final ConteoFisicoService servicio;

    public ConteoFisicoController(ConteoFisicoService servicio) {
        this.servicio = servicio;
    }

    /**
     * GET : lista conteos; filtro opcional ?estado=PENDIENTE|EN_PROCESO|FINALIZADO
     */
    @GetMapping
    public List<ConteoFisicoResponse> listar(@RequestParam(required = false) EstadoConteo estado) {
        return servicio.listar(estado);
    }

    @GetMapping("/{id}")
    public ConteoFisicoResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    /**
     * POST : crea un conteo en estado PENDIENTE (cuerpo opcional: {"fecha":
     * "2026-12-08"}).
     */
    @PostMapping
    public ResponseEntity<ConteoFisicoResponse> crear(@Valid @RequestBody(required = false) ConteoFisicoRequest datos) {
        ConteoFisicoResponse creado = servicio.crear(datos);
        return ResponseEntity.created(URI.create("/api/conteos-fisicos/" + creado.idConteo())).body(creado);
    }

    /** POST /{id}/detalles : registra la cantidad contada de un ítem. */
    @PostMapping("/{id}/detalles")
    public ResponseEntity<ConteoFisicoResponse> agregarDetalle(@PathVariable Integer id,
            @Valid @RequestBody ConteoDetalleRequest datos) {
        return ResponseEntity.status(201).body(servicio.agregarDetalle(id, datos));
    }

    /**
     * DELETE /{id}/detalles/{idDetalle} : quita una línea de un conteo no
     * finalizado.
     */
    @DeleteMapping("/{id}/detalles/{idDetalle}")
    public ConteoFisicoResponse eliminarDetalle(@PathVariable Integer id, @PathVariable Integer idDetalle) {
        return servicio.eliminarDetalle(id, idDetalle);
    }

    /** PATCH /{id}/finalizar : cierra el conteo. */
    @PatchMapping("/{id}/finalizar")
    public ConteoFisicoResponse finalizar(@PathVariable Integer id) {
        return servicio.finalizar(id);
    }
}
