package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.EntradaMateriaPrima;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de las entradas de materia prima. */
public interface EntradaMateriaPrimaRepository extends JpaRepository<EntradaMateriaPrima, Integer> {

    /**
     * Lista entradas con filtros opcionales por materia prima, proveedor y rango de
     * fechas
     * (ambos extremos incluidos), de la más reciente a la más antigua.
     */
    @Query("""
            SELECT e FROM EntradaMateriaPrima e
              JOIN FETCH e.materiaPrima m
              JOIN FETCH e.proveedor p
            WHERE (:idMateriaPrima IS NULL OR m.idMaterial = :idMateriaPrima)
              AND (:idProveedor IS NULL OR p.idProveedor = :idProveedor)
              AND (:desde IS NULL OR e.fecha >= :desde)
              AND (:hasta IS NULL OR e.fecha <= :hasta)
            ORDER BY e.fecha DESC, e.idMovimiento DESC
            """)
    List<EntradaMateriaPrima> buscar(@Param("idMateriaPrima") Integer idMateriaPrima,
            @Param("idProveedor") Integer idProveedor,
            @Param("desde") LocalDate desde,
            @Param("hasta") LocalDate hasta);

    /**
     * Consulta una entrada trayendo materia prima y proveedor en la misma consulta.
     */
    @Query("""
            SELECT e FROM EntradaMateriaPrima e
              JOIN FETCH e.materiaPrima
              JOIN FETCH e.proveedor
            WHERE e.idMovimiento = :id
            """)
    Optional<EntradaMateriaPrima> buscarPorId(@Param("id") Integer id);
}
