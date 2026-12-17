package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Acceso a datos de los usuarios. */
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    boolean existsByUsernameIgnoreCase(String username);

    /** True si algún usuario tiene el rol (impide eliminarlo). */
    boolean existsByRolIdRol(Integer idRol);

    /** Lista usuarios con filtros opcionales por rol y por estado activo. */
    @Query("""
            SELECT u FROM Usuario u
              JOIN FETCH u.rol r
            WHERE (:idRol IS NULL OR r.idRol = :idRol)
              AND (:soloActivos = FALSE OR u.activo = TRUE)
            ORDER BY u.nombre
            """)
    List<Usuario> buscar(@Param("idRol") Integer idRol, @Param("soloActivos") boolean soloActivos);
}