package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Acceso a datos de proveedores. JpaRepository aporta el CRUD básico. */
public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {
    /** Todos los proveedores ordenados por nombre. */
    List<Proveedor> findAllByOrderByNombreAsc();

    /**
     * Proveedores cuyo nombre contiene el texto (sin distinguir mayúsculas),
     * ordenados por nombre.
     */
    List<Proveedor> findByNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);
}
