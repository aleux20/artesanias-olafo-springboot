package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.IngresoProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de los ingresos de producto terminado. */
public interface IngresoProductoRepository extends JpaRepository<IngresoProducto, Integer> {
  /**
   * Lista ingresos con filtros opcionales por producto y rango de fechas
   * (ambos extremos incluidos), del más reciente al más antiguo.
   */
  @Query("""
      SELECT i FROM IngresoProducto i
        JOIN FETCH i.producto p
      WHERE (:idProducto IS NULL OR p.idProducto = :idProducto)
        AND (:desde IS NULL OR i.fecha >= :desde)
        AND (:hasta IS NULL OR i.fecha <= :hasta)
      ORDER BY i.fecha DESC, i.idMovimiento DESC
      """)
  List<IngresoProducto> buscar(@Param("idProducto") Integer idProducto,
      @Param("desde") LocalDate desde,
      @Param("hasta") LocalDate hasta);

  /** Consulta un ingreso trayendo el producto en la misma consulta. */
  @Query("""
      SELECT i FROM IngresoProducto i
        JOIN FETCH i.producto
      WHERE i.idMovimiento = :id
      """)
  Optional<IngresoProducto> buscarPorId(@Param("id") Integer id);
}
