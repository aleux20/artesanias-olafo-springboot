package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.PermisoRequest;
import com.olafo.artesaniasOlafoBackend.dto.PermisoResponse;
import com.olafo.artesaniasOlafoBackend.service.PermisoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints REST del módulo Permiso. Base: http://localhost:8080/api/permisos
 */
@RestController
@RequestMapping("/api/permisos")
public class PermisoController {
    private final PermisoService servicio;

    public PermisoController(PermisoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<PermisoResponse> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public PermisoResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    @PostMapping
    public ResponseEntity<PermisoResponse> crear(@Valid @RequestBody PermisoRequest datos) {
        PermisoResponse creado = servicio.crear(datos);
        return ResponseEntity.created(URI.create("/api/permisos/" + creado.idPermiso())).body(creado);
    }

    @PutMapping("/{id}")
    public PermisoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody PermisoRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
