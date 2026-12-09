package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.SalidaMateriaPrima;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de las salidas de materia prima. */
public interface SalidaMateriaPrimaRepository extends JpaRepository<SalidaMateriaPrima, Integer> {
  /**
   * Lista salidas con filtros opcionales por materia prima y rango de fechas
   * (ambos extremos incluidos), de la más reciente a la más antigua.
   */
  @Query("""
      SELECT s FROM SalidaMateriaPrima s
        JOIN FETCH s.materiaPrima m
      WHERE (:idMateriaPrima IS NULL OR m.idMaterial = :idMateriaPrima)
        AND (:desde IS NULL OR s.fecha >= :desde)
        AND (:hasta IS NULL OR s.fecha <= :hasta)
      ORDER BY s.fecha DESC, s.idMovimiento DESC
      """)
  List<SalidaMateriaPrima> buscar(@Param("idMateriaPrima") Integer idMateriaPrima,
      @Param("desde") LocalDate desde,
      @Param("hasta") LocalDate hasta);

  /** Consulta una salida trayendo la materia prima en la misma consulta. */
  @Query("""
      SELECT s FROM SalidaMateriaPrima s
        JOIN FETCH s.materiaPrima
      WHERE s.idMovimiento = :id
      """)
  Optional<SalidaMateriaPrima> buscarPorId(@Param("id") Integer id);
}
