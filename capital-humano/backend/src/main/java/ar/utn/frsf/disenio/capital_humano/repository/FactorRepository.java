package ar.utn.frsf.disenio.capital_humano.repository;

import ar.utn.frsf.disenio.capital_humano.model.Factor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FactorRepository extends JpaRepository<Factor, Long> {

    List<Factor> findByCompetenciaIdOrderByNombreAsc(Long competenciaId);

    /** CU015 (Paso 2 / 2.A): verifica si la competencia tiene factores activos asociados. */
    boolean existsByCompetenciaIdAndActivoTrue(Long competenciaId);

    /**
     * CU016 - Gestionar Factores (pasos 3 y 4).
     * Busca factores activos cuyo nombre y/o nombre de competencia contengan los filtros
     * ingresados (case-insensitive) y los devuelve ordenados por nombre de factor.
     */
    @Query("""
            SELECT f FROM Factor f
            JOIN FETCH f.competencia c
            WHERE f.activo = true
              AND LOWER(f.nombre) LIKE LOWER(CONCAT('%', :nombreFactor, '%'))
              AND LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombreCompetencia, '%'))
            ORDER BY f.nombre ASC
            """)
    List<Factor> buscarPorFiltros(
            @Param("nombreFactor") String nombreFactor,
            @Param("nombreCompetencia") String nombreCompetencia);

    /**
     * existePorCodigoONombre del diseño (CU017 - flujo 2.B).
     * La comparacion no distingue mayusculas de minusculas.
     */
    boolean existsByCodigoIgnoreCaseOrNombreIgnoreCase(String codigo, String nombre);

    /** existeNroOrden del diseño (CU017 - flujo 2.C). */
    boolean existsByCompetenciaIdAndNroOrden(Long competenciaId, Integer nroOrden);
}