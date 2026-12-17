package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.ProveedorRequest;
import com.olafo.artesaniasOlafoBackend.dto.ProveedorResponse;
import com.olafo.artesaniasOlafoBackend.service.ProveedorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Endpoints REST del módulo Proveedor.
 * Base: http://localhost:8080/api/proveedores
 */
@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {

    private final ProveedorService servicio;

    public ProveedorController(ProveedorService servicio) {
        this.servicio = servicio;
    }

    /** GET /api/proveedores : lista proveedores. Filtro opcional: ?nombre=texto */
    @GetMapping
    public List<ProveedorResponse> listar(@RequestParam(required = false) String nombre) {
        return servicio.listar(nombre);
    }

    /** GET /api/proveedores/{id} : consulta un proveedor. */
    @GetMapping("/{id}")
    public ProveedorResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    /** POST /api/proveedores : registra un proveedor (responde 201 Created). */
    @PostMapping
    public ResponseEntity<ProveedorResponse> crear(@Valid @RequestBody ProveedorRequest datos) {
        ProveedorResponse creado = servicio.crear(datos);
        return ResponseEntity
                .created(URI.create("/api/proveedores/" + creado.idProveedor()))
                .body(creado);
    }

    /** PUT /api/proveedores/{id} : actualiza un proveedor. */
    @PutMapping("/{id}")
    public ProveedorResponse actualizar(@PathVariable Integer id,
            @Valid @RequestBody ProveedorRequest datos) {
        return servicio.actualizar(id, datos);
    }

    /**
     * DELETE /api/proveedores/{id} : elimina un proveedor (responde 204 No
     * Content).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}