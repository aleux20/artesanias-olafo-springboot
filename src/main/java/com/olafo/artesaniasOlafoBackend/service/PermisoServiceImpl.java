package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.PermisoRequest;
import com.olafo.artesaniasOlafoBackend.dto.PermisoResponse;
import com.olafo.artesaniasOlafoBackend.model.Permiso;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.PermisoRepository;
import com.olafo.artesaniasOlafoBackend.repository.RolPermisoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Implementación de PermisoService: el nombre del permiso es único. */
@Service
@Transactional
public class PermisoServiceImpl implements PermisoService {
    private final PermisoRepository repositorio;
    private final RolPermisoRepository asignaciones;

    public PermisoServiceImpl(PermisoRepository repositorio, RolPermisoRepository asignaciones) {
        this.repositorio = repositorio;
        this.asignaciones = asignaciones;
    }

    @Override
    public PermisoResponse crear(PermisoRequest datos) {
        String nombre = datos.nombre().trim();
        if (repositorio.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe un permiso con el nombre '" + nombre + "'");
        }
        Permiso permiso = new Permiso();
        copiar(datos, permiso);
        return PermisoResponse.desde(repositorio.save(permiso));
    }

    @Override
    @Transactional(readOnly = true)
    public PermisoResponse obtener(Integer id) {
        return PermisoResponse.desde(buscar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermisoResponse> listar() {
        return repositorio.findAllByOrderByNombreAsc().stream().map(PermisoResponse::desde).toList();
    }

    @Override
    public PermisoResponse actualizar(Integer id, PermisoRequest datos) {
        Permiso permiso = buscar(id);
        String nombre = datos.nombre().trim();
        if (repositorio.existsByNombreIgnoreCaseAndIdPermisoNot(nombre, id)) {
            throw new ReglaNegocioException("Ya existe un permiso con el nombre '" + nombre + "'");
        }
        copiar(datos, permiso);
        return PermisoResponse.desde(repositorio.save(permiso));
    }

    @Override
    public void eliminar(Integer id) {
        Permiso permiso = buscar(id);
        if (asignaciones.existsByPermisoIdPermiso(id)) {
            throw new ReglaNegocioException(
                    "El permiso '" + permiso.getNombre() + "' está asignado a uno o más roles; quítelo primero");
        }
        repositorio.delete(permiso);
    }

    private void copiar(PermisoRequest datos, Permiso permiso) {
        permiso.setNombre(datos.nombre().trim());
        permiso.setDescripcion(datos.descripcion());
    }

    private Permiso buscar(Integer id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el permiso con id " + id));
    }
}
