package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.SalidaProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de las salidas de producto terminado. */
public interface SalidaProductoRepository extends JpaRepository<SalidaProducto, Integer> {
  /**
   * Lista salidas con filtros opcionales por producto y rango de fechas
   * (ambos extremos incluidos), de la más reciente a la más antigua.
   */
  @Query("""
      SELECT s FROM SalidaProducto s
        JOIN FETCH s.producto p
      WHERE (:idProducto IS NULL OR p.idProducto = :idProducto)
        AND (:desde IS NULL OR s.fecha >= :desde)
        AND (:hasta IS NULL OR s.fecha <= :hasta)
      ORDER BY s.fecha DESC, s.idMovimiento DESC
      """)
  List<SalidaProducto> buscar(@Param("idProducto") Integer idProducto,
      @Param("desde") LocalDate desde,
      @Param("hasta") LocalDate hasta);

  /** Consulta una salida trayendo el producto en la misma consulta. */
  @Query("""
      SELECT s FROM SalidaProducto s
        JOIN FETCH s.producto
      WHERE s.idMovimiento = :id
      """)
  Optional<SalidaProducto> buscarPorId(@Param("id") Integer id);
}
