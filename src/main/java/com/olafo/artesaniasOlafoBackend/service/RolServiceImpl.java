package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.AsignacionPermisoResponse;
import com.olafo.artesaniasOlafoBackend.dto.RolPermisosRequest;
import com.olafo.artesaniasOlafoBackend.dto.RolRequest;
import com.olafo.artesaniasOlafoBackend.dto.RolResponse;
import com.olafo.artesaniasOlafoBackend.model.Permiso;
import com.olafo.artesaniasOlafoBackend.model.Rol;
import com.olafo.artesaniasOlafoBackend.model.RolPermiso;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.PermisoRepository;
import com.olafo.artesaniasOlafoBackend.repository.RolRepository;
import com.olafo.artesaniasOlafoBackend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación de RolService: nombre único; no se elimina un rol que tenga
 * usuarios.
 */
@Service
@Transactional
public class RolServiceImpl implements RolService {
    private final RolRepository repositorio;
    private final PermisoRepository permisoRepositorio;
    private final UsuarioRepository usuarioRepositorio;

    public RolServiceImpl(RolRepository repositorio, PermisoRepository permisoRepositorio,
            UsuarioRepository usuarioRepositorio) {
        this.repositorio = repositorio;
        this.permisoRepositorio = permisoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    public RolResponse crear(RolRequest datos) {
        String nombre = datos.nombre().trim();
        if (repositorio.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe un rol con el nombre '" + nombre + "'");
        }
        Rol rol = new Rol();
        rol.setNombre(nombre);
        rol.setDescripcion(datos.descripcion());
        return RolResponse.desde(repositorio.save(rol));
    }

    @Override
    @Transactional(readOnly = true)
    public RolResponse obtener(Integer id) {
        return RolResponse.desde(buscar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RolResponse> listar() {
        return repositorio.listarConPermisos().stream().map(RolResponse::desde).toList();
    }

    @Override
    public RolResponse actualizar(Integer id, RolRequest datos) {
        Rol rol = buscar(id);
        String nombre = datos.nombre().trim();
        if (repositorio.existsByNombreIgnoreCaseAndIdRolNot(nombre, id)) {
            throw new ReglaNegocioException("Ya existe un rol con el nombre '" + nombre + "'");
        }
        rol.setNombre(nombre);
        rol.setDescripcion(datos.descripcion());
        return RolResponse.desde(repositorio.save(rol));
    }

    @Override
    public void eliminar(Integer id) {
        Rol rol = buscar(id);
        if (usuarioRepositorio.existsByRolIdRol(id)) {
            throw new ReglaNegocioException(
                    "El rol '" + rol.getNombre() + "' tiene usuarios asignados y no se puede eliminar");
        }
        repositorio.delete(rol);
    }

    @Override
    public RolResponse asignarPermisos(Integer id, RolPermisosRequest datos) {
        Rol rol = buscar(id);
        // Primero se valida que todos los permisos existan, para no dejar el rol a
        // medias
        Map<Integer, Permiso> pedidos = new LinkedHashMap<>();
        for (Integer idPermiso : datos.idsPermisos()) {
            pedidos.put(idPermiso, buscarPermiso(idPermiso));
        }
        // Se quitan los que ya no están y se agregan solo los nuevos (así se conserva
        // la fecha de los que siguen)
        rol.getAsignaciones().removeIf(a -> !pedidos.containsKey(a.getPermiso().getIdPermiso()));
        pedidos.forEach((idPermiso, permiso) -> {
            if (!tiene(rol, idPermiso)) {
                rol.getAsignaciones().add(new RolPermiso(rol, permiso));
            }
        });
        return RolResponse.desde(repositorio.save(rol));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsignacionPermisoResponse> consultarPermisosPorRol(Integer idRol) {
        return buscar(idRol).getAsignaciones().stream()
                .sorted(Comparator.comparing((RolPermiso a) -> a.getPermiso().getNombre()))
                .map(AsignacionPermisoResponse::desde)
                .toList();
    }

    @Override
    public RolResponse asignarPermiso(Integer idRol, Integer idPermiso) {
        Rol rol = buscar(idRol);
        Permiso permiso = buscarPermiso(idPermiso);
        if (tiene(rol, idPermiso)) {
            throw new ReglaNegocioException("El rol '" + rol.getNombre()
                    + "' ya tiene asignado el permiso '" + permiso.getNombre() + "'");
        }
        rol.getAsignaciones().add(new RolPermiso(rol, permiso));
        return RolResponse.desde(repositorio.save(rol));
    }

    @Override
    public RolResponse revocarPermiso(Integer idRol, Integer idPermiso) {
        Rol rol = buscar(idRol);
        boolean quitado = rol.getAsignaciones().removeIf(a -> a.getPermiso().getIdPermiso().equals(idPermiso));
        if (!quitado) {
            throw new RecursoNoEncontradoException(
                    "El rol " + idRol + " no tiene asignado el permiso con id " + idPermiso);
        }
        return RolResponse.desde(repositorio.save(rol));
    }

    private boolean tiene(Rol rol, Integer idPermiso) {
        return rol.getAsignaciones().stream().anyMatch(a -> a.getPermiso().getIdPermiso().equals(idPermiso));
    }

    private Permiso buscarPermiso(Integer idPermiso) {
        return permisoRepositorio.findById(idPermiso)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el permiso con id " + idPermiso));
    }

    private Rol buscar(Integer id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol con id " + id));
    }
}
