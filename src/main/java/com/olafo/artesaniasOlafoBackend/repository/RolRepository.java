package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/** Acceso a datos de los roles. */
public interface RolRepository extends JpaRepository<Rol, Integer> {
  boolean existsByNombreIgnoreCase(String nombre);

  boolean existsByNombreIgnoreCaseAndIdRolNot(String nombre, Integer idRol);

  @Query("""
      SELECT DISTINCT r FROM Rol r
        LEFT JOIN FETCH r.asignaciones a
        LEFT JOIN FETCH a.permiso
      ORDER BY r.nombre
      """)
  List<Rol> listarConPermisos();
}
