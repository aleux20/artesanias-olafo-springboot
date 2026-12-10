package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.AjusteInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de los ajustes de inventario. */
public interface AjusteInventarioRepository extends JpaRepository<AjusteInventario, Integer> {
  /**
   * Lista ajustes con filtros opcionales por ítem y rango de fechas, del más
   * reciente al más antiguo.
   */
  @Query("""
      SELECT a FROM AjusteInventario a
        LEFT JOIN FETCH a.materiaPrima m
        LEFT JOIN FETCH a.producto p
        JOIN FETCH a.usuario
      WHERE (:idMaterial IS NULL OR m.idMaterial = :idMaterial)
        AND (:idProducto IS NULL OR p.idProducto = :idProducto)
        AND (:desde IS NULL OR a.fecha >= :desde)
        AND (:hasta IS NULL OR a.fecha <= :hasta)
      ORDER BY a.fecha DESC, a.idAjuste DESC
      """)
  List<AjusteInventario> buscar(@Param("idMaterial") Integer idMaterial,
      @Param("idProducto") Integer idProducto,
      @Param("desde") LocalDate desde,
      @Param("hasta") LocalDate hasta);

  @Query("""
      SELECT a FROM AjusteInventario a
        LEFT JOIN FETCH a.materiaPrima
        LEFT JOIN FETCH a.producto
        JOIN FETCH a.usuario
      WHERE a.idAjuste = :id
      """)
  Optional<AjusteInventario> buscarPorId(@Param("id") Integer id);
}
