package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.MateriaPrimaRequest;
import com.olafo.artesaniasOlafoBackend.dto.MateriaPrimaResponse;
import com.olafo.artesaniasOlafoBackend.service.MateriaPrimaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
 * Endpoints REST del módulo Materia prima.
 * Base: http://localhost:8080/api/materias-primas
 */
@RestController
@RequestMapping("/api/materias-primas")
public class MateriaPrimaController {
    private final MateriaPrimaService servicio;

    public MateriaPrimaController(MateriaPrimaService servicio) {
        this.servicio = servicio;
    }

    /**
     * GET /api/materias-primas : lista materias primas.
     * Filtros opcionales: ?nombre=lana, ?soloActivas=true y ?bajoMinimo=true
     */
    @GetMapping
    public List<MateriaPrimaResponse> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(defaultValue = "false") boolean soloActivas,
            @RequestParam(defaultValue = "false") boolean bajoMinimo) {
        return servicio.listar(nombre, soloActivas, bajoMinimo);
    }

    /** GET /api/materias-primas/{id} : consulta una materia prima. */
    @GetMapping("/{id}")
    public MateriaPrimaResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    /**
     * POST /api/materias-primas : registra una materia prima (responde 201
     * Created).
     */
    @PostMapping
    public ResponseEntity<MateriaPrimaResponse> crear(@Valid @RequestBody MateriaPrimaRequest datos) {
        MateriaPrimaResponse creada = servicio.crear(datos);
        return ResponseEntity
                .created(URI.create("/api/materias-primas/" + creada.idMaterial()))
                .body(creada);
    }

    /** PUT /api/materias-primas/{id} : actualiza una materia prima. */
    @PutMapping("/{id}")
    public MateriaPrimaResponse actualizar(@PathVariable Integer id,
            @Valid @RequestBody MateriaPrimaRequest datos) {
        return servicio.actualizar(id, datos);
    }

    /**
     * DELETE /api/materias-primas/{id} : eliminación lógica, queda inactiva (204).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inactivar(@PathVariable Integer id) {
        servicio.inactivar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /api/materias-primas/{id}/activar : reactiva una materia prima
     * inactiva.
     */
    @PatchMapping("/{id}/activar")
    public MateriaPrimaResponse reactivar(@PathVariable Integer id) {
        return servicio.reactivar(id);
    }
}
