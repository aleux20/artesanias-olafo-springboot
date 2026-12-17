package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.AsignacionPermisoResponse;
import com.olafo.artesaniasOlafoBackend.dto.RolPermisosRequest;
import com.olafo.artesaniasOlafoBackend.dto.RolRequest;
import com.olafo.artesaniasOlafoBackend.dto.RolResponse;
import com.olafo.artesaniasOlafoBackend.service.RolService;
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

/** Endpoints REST del módulo Rol. Base: http://localhost:8080/api/roles */
@RestController
@RequestMapping("/api/roles")
public class RolController {
    private final RolService servicio;

    public RolController(RolService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<RolResponse> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    public RolResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    @PostMapping
    public ResponseEntity<RolResponse> crear(@Valid @RequestBody RolRequest datos) {
        RolResponse creado = servicio.crear(datos);
        return ResponseEntity.created(URI.create("/api/roles/" + creado.idRol())).body(creado);
    }

    @PutMapping("/{id}")
    public RolResponse actualizar(@PathVariable Integer id, @Valid @RequestBody RolRequest datos) {
        return servicio.actualizar(id, datos);
    }

    /** PUT /{id}/permisos : reemplaza los permisos del rol. */
    @PutMapping("/{id}/permisos")
    public RolResponse asignarPermisos(@PathVariable Integer id, @Valid @RequestBody RolPermisosRequest datos) {
        return servicio.asignarPermisos(id, datos);
    }

    /** GET /{id}/permisos : permisos del rol con su fecha de asignación. */
    @GetMapping("/{id}/permisos")
    public List<AsignacionPermisoResponse> consultarPermisos(@PathVariable Integer id) {
        return servicio.consultarPermisosPorRol(id);
    }

    /** POST /{id}/permisos/{idPermiso} : asigna un permiso al rol (201). */
    @PostMapping("/{id}/permisos/{idPermiso}")
    public ResponseEntity<RolResponse> asignarPermiso(@PathVariable Integer id, @PathVariable Integer idPermiso) {
        return ResponseEntity.status(201).body(servicio.asignarPermiso(id, idPermiso));
    }

    /** DELETE /{id}/permisos/{idPermiso} : revoca un permiso del rol. */
    @DeleteMapping("/{id}/permisos/{idPermiso}")
    public RolResponse revocarPermiso(@PathVariable Integer id, @PathVariable Integer idPermiso) {
        return servicio.revocarPermiso(id, idPermiso);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
