package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.RolPermiso;
import com.olafo.artesaniasOlafoBackend.model.RolPermisoId;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de las asignaciones rol-permiso. */
public interface RolPermisoRepository extends JpaRepository<RolPermiso, RolPermisoId> {
    /** True si algún rol tiene asignado el permiso (impide eliminarlo). */
    boolean existsByPermisoIdPermiso(Integer idPermiso);
}
