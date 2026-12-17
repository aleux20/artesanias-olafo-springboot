package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.ConteoFisico;
import com.olafo.artesaniasOlafoBackend.enums.EstadoConteo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Acceso a datos de los conteos físicos. */
public interface ConteoFisicoRepository extends JpaRepository<ConteoFisico, Integer> {
    /**
     * Lista conteos (sin detalles), filtrando opcionalmente por estado; el más
     * reciente primero.
     */
    @Query("""
            SELECT c FROM ConteoFisico c
            WHERE (:estado IS NULL OR c.estado = :estado)
            ORDER BY c.fecha DESC, c.idConteo DESC
            """)
    List<ConteoFisico> buscar(@Param("estado") EstadoConteo estado);
}
