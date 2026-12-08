package com.olafo.artesaniasOlafoBackend.repository;

import com.olafo.artesaniasOlafoBackend.model.MateriaPrima;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Acceso a datos de materias primas. */
public interface MateriaPrimaRepository extends JpaRepository<MateriaPrima, Integer> {
        /**
         * Lista materias primas con filtros opcionales: nombre (contiene, sin
         * distinguir
         * mayúsculas), solo activas y solo las que están en o bajo el stock mínimo
         * (RF-03, RF-05).
         */
        @Query("""
                        SELECT m FROM MateriaPrima m
                        WHERE (:nombre IS NULL OR LOWER(m.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
                          AND (:soloActivas = false OR m.activo = true)
                          AND (:bajoMinimo = false OR m.stockActual <= m.stockMinimo)
                        ORDER BY m.nombre
                        """)
        List<MateriaPrima> buscar(@Param("nombre") String nombre,
                        @Param("soloActivas") boolean soloActivas,
                        @Param("bajoMinimo") boolean bajoMinimo);

        /**
         * Consulta una materia prima bloqueándola para escritura hasta terminar la
         * transacción.
         * Evita que dos entradas simultáneas sobre el mismo material pisen el stock una
         * a la otra.
         */
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT m FROM MateriaPrima m WHERE m.idMaterial = :id")
        Optional<MateriaPrima> buscarParaActualizar(@Param("id") Integer id);
}
