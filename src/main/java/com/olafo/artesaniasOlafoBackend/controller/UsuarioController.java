package com.olafo.artesaniasOlafoBackend.controller;

import com.olafo.artesaniasOlafoBackend.dto.CambiarPasswordRequest;
import com.olafo.artesaniasOlafoBackend.dto.UsuarioActualizarRequest;
import com.olafo.artesaniasOlafoBackend.dto.UsuarioCrearRequest;
import com.olafo.artesaniasOlafoBackend.dto.UsuarioResponse;
import com.olafo.artesaniasOlafoBackend.service.UsuarioService;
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
 * Endpoints REST del módulo Usuario (sin autenticación por ahora).
 * Base: http://localhost:8080/api/usuarios
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    /** GET : filtros opcionales ?idRol= y ?soloActivos=true */
    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) Integer idRol,
            @RequestParam(defaultValue = "false") boolean soloActivos) {
        return servicio.listar(idRol, soloActivos);
    }

    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Integer id) {
        return servicio.obtener(id);
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioCrearRequest datos) {
        UsuarioResponse creado = servicio.crear(datos);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.idUsuario())).body(creado);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Integer id, @Valid @RequestBody UsuarioActualizarRequest datos) {
        return servicio.actualizar(id, datos);
    }

    /** PATCH /{id}/password : cambia la contraseña (204 sin cuerpo). */
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> cambiarPassword(@PathVariable Integer id,
            @Valid @RequestBody CambiarPasswordRequest datos) {
        servicio.cambiarPassword(id, datos);
        return ResponseEntity.noContent().build();
    }

    /** DELETE : eliminación lógica (activo = 0). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inactivar(@PathVariable Integer id) {
        servicio.inactivar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activar")
    public UsuarioResponse reactivar(@PathVariable Integer id) {
        return servicio.reactivar(id);
    }
}
