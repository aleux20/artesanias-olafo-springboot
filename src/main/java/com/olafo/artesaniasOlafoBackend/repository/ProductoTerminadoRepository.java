package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.ProductoTerminado;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Acceso a datos de productos terminados. */
public interface ProductoTerminadoRepository extends JpaRepository<ProductoTerminado, Integer> {
  /** ¿La categoría tiene productos asociados? Se usa antes de eliminarla. */
  boolean existsByCategoriaIdCategoria(Integer idCategoria);

  /**
   * Lista productos con filtros opcionales por categoría, por nombre (contiene,
   * sin distinguir mayúsculas) y por estado activo (RF-08).
   * Se usa JOIN FETCH para traer la categoría en la misma consulta.
   */
  @Query("""
      SELECT p FROM ProductoTerminado p JOIN FETCH p.categoria c
      WHERE (:idCategoria IS NULL OR c.idCategoria = :idCategoria)
        AND (:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
        AND (:soloActivos = false OR p.activo = true)
      ORDER BY p.nombre
      """)
  List<ProductoTerminado> buscar(@Param("idCategoria") Integer idCategoria,
      @Param("nombre") String nombre,
      @Param("soloActivos") boolean soloActivos);

  /**
   * Consulta un producto bloqueándolo para escritura hasta terminar la
   * transacción.
   * Evita que dos movimientos simultáneos sobre el mismo producto pisen el stock.
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT p FROM ProductoTerminado p WHERE p.idProducto = :id")
  Optional<ProductoTerminado> buscarParaActualizar(@Param("id") Integer id);
}
