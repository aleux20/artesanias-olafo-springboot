package com.olafo.artesaniasOlafoBackend.service;

import com.olafo.artesaniasOlafoBackend.dto.CambiarPasswordRequest;
import com.olafo.artesaniasOlafoBackend.dto.UsuarioActualizarRequest;
import com.olafo.artesaniasOlafoBackend.dto.UsuarioCrearRequest;
import com.olafo.artesaniasOlafoBackend.dto.UsuarioResponse;
import com.olafo.artesaniasOlafoBackend.model.Rol;
import com.olafo.artesaniasOlafoBackend.model.Usuario;
import com.olafo.artesaniasOlafoBackend.exception.RecursoNoEncontradoException;
import com.olafo.artesaniasOlafoBackend.exception.ReglaNegocioException;
import com.olafo.artesaniasOlafoBackend.repository.RolRepository;
import com.olafo.artesaniasOlafoBackend.repository.UsuarioRepository;
import com.olafo.artesaniasOlafoBackend.util.PasswordHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación de UsuarioService: username único, contraseña cifrada y
 * borrado lógico.
 */
@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {
    private final UsuarioRepository repositorio;
    private final RolRepository rolRepositorio;

    public UsuarioServiceImpl(UsuarioRepository repositorio, RolRepository rolRepositorio) {
        this.repositorio = repositorio;
        this.rolRepositorio = rolRepositorio;
    }

    @Override
    public UsuarioResponse crear(UsuarioCrearRequest datos) {
        String username = datos.username().trim();
        if (repositorio.existsByUsernameIgnoreCase(username)) {
            throw new ReglaNegocioException("Ya existe un usuario con el nombre de usuario '" + username + "'");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(datos.nombre().trim());
        usuario.setUsername(username);
        usuario.setPasswordHash(PasswordHasher.hash(datos.password()));
        usuario.setActivo(true);
        usuario.setRol(buscarRol(datos.idRol()));
        return UsuarioResponse.desde(repositorio.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Integer id) {
        return UsuarioResponse.desde(buscar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Integer idRol, boolean soloActivos) {
        return repositorio.buscar(idRol, soloActivos).stream().map(UsuarioResponse::desde).toList();
    }

    @Override
    public UsuarioResponse actualizar(Integer id, UsuarioActualizarRequest datos) {
        Usuario usuario = buscar(id);
        usuario.setNombre(datos.nombre().trim());
        usuario.setRol(buscarRol(datos.idRol()));
        return UsuarioResponse.desde(repositorio.save(usuario));
    }

    @Override
    public void cambiarPassword(Integer id, CambiarPasswordRequest datos) {
        Usuario usuario = buscar(id);
        usuario.setPasswordHash(PasswordHasher.hash(datos.password()));
        repositorio.save(usuario);
    }

    @Override
    public void inactivar(Integer id) {
        Usuario usuario = buscar(id);
        usuario.setActivo(false);
        repositorio.save(usuario);
    }

    @Override
    public UsuarioResponse reactivar(Integer id) {
        Usuario usuario = buscar(id);
        usuario.setActivo(true);
        return UsuarioResponse.desde(repositorio.save(usuario));
    }

    private Usuario buscar(Integer id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
    }

    private Rol buscarRol(Integer idRol) {
        return rolRepositorio.findById(idRol)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol con id " + idRol));
    }
}
