package ar.utn.frsf.disenio.capital_humano.repository;

import ar.utn.frsf.disenio.capital_humano.model.Factor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FactorRepository extends JpaRepository<Factor, Long> {

    List<Factor> findByCompetenciaIdOrderByNombreAsc(Long competenciaId);

    /**
     * existePorCodigoONombre del diseño (CU017 - flujo 2.B).
     * La comparacion no distingue mayusculas de minusculas.
     */
    boolean existsByCodigoIgnoreCaseOrNombreIgnoreCase(String codigo, String nombre);

    /** existeNroOrden del diseño (CU017 - flujo 2.C). */
    boolean existsByCompetenciaIdAndNroOrden(Long competenciaId, Integer nroOrden);
}
