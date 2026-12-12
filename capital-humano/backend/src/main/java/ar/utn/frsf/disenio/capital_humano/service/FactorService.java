package ar.utn.frsf.disenio.capital_humano.service;

import ar.utn.frsf.disenio.capital_humano.dto.FactorDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.RecursoNoEncontradoException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.model.Competencia;
import ar.utn.frsf.disenio.capital_humano.model.Factor;
import ar.utn.frsf.disenio.capital_humano.repository.CompetenciaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.FactorRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * GestorFactor del diseño: logica de negocio de los factores.
 */
@Service
public class FactorService {

    /** FactorDAO del diseño. */
    private final FactorRepository factorRepository;

    /** CompetenciaDAO del diseño (para asociar el factor a su competencia en el paso 3). */
    private final CompetenciaRepository competenciaRepository;

    public FactorService(FactorRepository factorRepository, CompetenciaRepository competenciaRepository) {
        this.factorRepository = factorRepository;
        this.competenciaRepository = competenciaRepository;
    }

    /**
     * CU016 - Gestionar Factores (pasos 3 y 4).
     * Busca factores activos filtrando por nombre de factor y/o nombre de competencia
     * con criterio "contiene", ordenados alfabéticamente por nombre de factor.
     */
    @Transactional(readOnly = true)
    public List<FactorDTO> buscar(String nombreFactor, String nombreCompetencia) {
        String filtroFactor = normalizarFiltro(nombreFactor);
        String filtroCompetencia = normalizarFiltro(nombreCompetencia);
        return factorRepository.buscarPorFiltros(filtroFactor, filtroCompetencia).stream()
                .map(this::aDTO)
                .toList();
    }

    /**
     * Factores de una competencia (CU017 y CU021).
     */
    @Transactional(readOnly = true)
    public List<FactorDTO> buscarPorCompetencia(Long competenciaId) {
        return factorRepository.findByCompetenciaIdOrderByNombreAsc(competenciaId).stream()
                .map(this::aDTO)
                .toList();
    }

    /**
     * CU017 - Dar de alta Factor.
     */
    @Transactional
    public FactorDTO darAlta(FactorDTO dto) {
        String codigo = normalizar(dto == null ? null : dto.codigo());
        String nombre = normalizar(dto == null ? null : dto.nombre());
        String descripcion = normalizar(dto == null ? null : dto.descripcion());
        Long competenciaId = dto == null ? null : dto.competenciaId();
        Integer nroOrden = dto == null ? null : dto.nroOrden();

        List<String> omisiones = new ArrayList<>();
        if (codigo == null) {
            omisiones.add("El código es obligatorio");
        }
        if (nombre == null) {
            omisiones.add("El nombre es obligatorio");
        }
        if (descripcion == null) {
            omisiones.add("La descripción es obligatoria");
        }
        if (competenciaId == null) {
            omisiones.add("La competencia es obligatoria");
        }
        if (nroOrden == null) {
            omisiones.add("El nro de orden es obligatorio");
        } else if (nroOrden < 1) {
            omisiones.add("El nro de orden debe ser mayor a 0");
        }
        if (!omisiones.isEmpty()) {
            throw new SolicitudInvalidaException("Faltan datos obligatorios", omisiones);
        }

        if (factorRepository.existsByCodigoIgnoreCaseOrNombreIgnoreCase(codigo, nombre)) {
            throw new ConflictoException(
                    "Ya existe un factor con ese código y/o nombre",
                    List.of("Código: " + codigo, "Nombre: " + nombre));
        }

        if (factorRepository.existsByCompetenciaIdAndNroOrden(competenciaId, nroOrden)) {
            throw new ConflictoException(
                    "El nro de orden ya existe para la competencia seleccionada",
                    List.of("Nro de orden: " + nroOrden));
        }

        Competencia competencia = competenciaRepository.findById(competenciaId)
                .filter(Competencia::getActiva)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la competencia con id " + competenciaId));

        Factor guardado = factorRepository.save(
                new Factor(codigo, nombre, descripcion, nroOrden, competencia));

        return aDTO(guardado);
    }

    private String normalizar(String valor) {
        return Optional.ofNullable(valor)
                .map(String::trim)
                .filter(v -> !v.isEmpty())
                .map(v -> v.toUpperCase(Locale.ROOT))
                .orElse(null);
    }

    private String normalizarFiltro(String valor) {
        return Optional.ofNullable(valor)
                .map(String::trim)
                .orElse("");
    }

    /** convertirAFactorDTO del diagrama: entidad -> DTO que se devuelve a la pantalla. */
    private FactorDTO aDTO(Factor f) {
        return new FactorDTO(
                f.getId(),
                f.getCodigo(),
                f.getNombre(),
                f.getDescripcion(),
                f.getCompetencia().getId(),
                f.getCompetencia().getNombre(),
                f.getNroOrden());
    }
}