package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Acceso a datos de los permisos. */
public interface PermisoRepository extends JpaRepository<Permiso, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdPermisoNot(String nombre, Integer idPermiso);

    List<Permiso> findAllByOrderByNombreAsc();
}
