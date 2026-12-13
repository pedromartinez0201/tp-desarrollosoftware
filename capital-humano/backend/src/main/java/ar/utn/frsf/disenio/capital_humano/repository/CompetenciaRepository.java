package ar.utn.frsf.disenio.capital_humano.repository;

import ar.utn.frsf.disenio.capital_humano.model.Competencia;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompetenciaRepository extends JpaRepository<Competencia, Long> {

    Optional<Competencia> findByIdAndActivaTrue(Long id);

    List<Competencia> findByActivaTrueOrderByNombreAsc();

    /** CU012 - buscarPorNombre del diseño (sobre competencias activas). */
    List<Competencia> findByActivaTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);

    /**
     * existePorCodigoONombre del diseño (CU013 - flujo 2.B).
     * La comparacion no distingue mayusculas de minusculas.
     */
    boolean existsByCodigoIgnoreCaseOrNombreIgnoreCase(String codigo, String nombre);
}