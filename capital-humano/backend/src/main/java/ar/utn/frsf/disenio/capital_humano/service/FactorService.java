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
 *
 * Relacion con el diagrama de secuencia del CU017 (diagramas/CU017 - DarAltaFactor.puml):
 *   - UI_AltaFactor      -> pantalla del frontend (o el POST /api/factores)
 *   - GestorFactor       -> esta clase
 *   - FactorDAO          -> FactorRepository
 *   - CompetenciaDAO     -> CompetenciaRepository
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
     * Factores de una competencia.
     *
     * CU017 - Mecanismo para gestionar el orden (Req. Especial): cuando el actor selecciona
     * una competencia, la pantalla llama a este metodo para mostrar los factores existentes
     * con su nro de orden y sugerir el siguiente libre.
     * Diagrama: GestorFactor.buscarPorCompetencia(competenciaId) -> FactorDAO.buscarPorCompetencia(competenciaId).
     * Tambien lo usa el combo de factores del CU021 - Dar de alta Pregunta.
     */
    @Transactional(readOnly = true)
    public List<FactorDTO> buscarPorCompetencia(Long competenciaId) {
        return factorRepository.findByCompetenciaIdOrderByNombreAsc(competenciaId).stream()
                .map(this::aDTO)
                .toList();
    }

    /**
     * CU017 - Dar de alta Factor.
     *
     * Corresponde al mensaje darAlta(factorDTO) del diagrama de secuencia.
     * Se ejecuta cuando el actor presiona "Aceptar" (paso 2 del flujo principal).
     * Los pasos 1 (mostrar la pantalla y cargar el combo de competencias), 4 y 5
     * ("¿Desea cargar otro?" SI/NO) son de la pantalla.
     *
     * @param dto codigo, nombre, descripcion, competencia y nro de orden ingresados por el consultor
     * @return el factor creado, con su id (paso 3)
     * @throws SolicitudInvalidaException   si faltan datos obligatorios (flujo 2.A); detalla TODAS las omisiones
     * @throws ConflictoException           si el codigo y/o nombre ya existen (2.B) o el nro de orden
     *                                      ya existe en la competencia (2.C)
     * @throws RecursoNoEncontradoException si la competencia seleccionada no existe o fue dada de baja
     */
    @Transactional
    public FactorDTO darAlta(FactorDTO dto) {

        // ------------------------------------------------------------------
        // Paso 2: el actor ingresa los datos y presiona "Aceptar".
        // Req. Especial: los datos literales se guardan SIEMPRE en mayusculas.
        // ------------------------------------------------------------------
        String codigo = normalizar(dto == null ? null : dto.codigo());
        String nombre = normalizar(dto == null ? null : dto.nombre());
        String descripcion = normalizar(dto == null ? null : dto.descripcion());
        Long competenciaId = dto == null ? null : dto.competenciaId();
        Integer nroOrden = dto == null ? null : dto.nroOrden();

        // ------------------------------------------------------------------
        // Flujo 2.A: el actor NO ingresa TODOS los datos.
        // Diagrama: omisiones = validarObligatorios(factorDTO)
        // Se juntan TODAS las omisiones para mostrarlas en un solo mensaje.
        // ------------------------------------------------------------------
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
            // 2.A.1: la pantalla muestra todas las omisiones -> 2.A.2: el CU vuelve al paso 2 (HTTP 400)
            throw new SolicitudInvalidaException("Faltan datos obligatorios", omisiones);
        }

        // ------------------------------------------------------------------
        // Flujo 2.B: el codigo y/o nombre ya existen.
        // Diagrama: FactorDAO.existePorCodigoONombre(codigo, nombre)
        // ------------------------------------------------------------------
        if (factorRepository.existsByCodigoIgnoreCaseOrNombreIgnoreCase(codigo, nombre)) {
            // 2.B.1: el sistema avisa de tal situacion -> 2.B.2: el CU vuelve al paso 2 (HTTP 409)
            throw new ConflictoException(
                    "Ya existe un factor con ese código y/o nombre",
                    List.of("Código: " + codigo, "Nombre: " + nombre));
        }

        // ------------------------------------------------------------------
        // Flujo 2.C: el nro de orden ya existe para la competencia seleccionada.
        // Diagrama: FactorDAO.existeNroOrden(competenciaId, nroOrden)
        // ------------------------------------------------------------------
        if (factorRepository.existsByCompetenciaIdAndNroOrden(competenciaId, nroOrden)) {
            // 2.C.1: el sistema avisa de tal situacion -> 2.C.2: el CU vuelve al paso 2 (HTTP 409)
            throw new ConflictoException(
                    "El nro de orden ya existe para la competencia seleccionada",
                    List.of("Nro de orden: " + nroOrden));
        }

        // ------------------------------------------------------------------
        // Paso 3: el sistema registra el factor.
        // Diagrama: CompetenciaDAO.buscar(competenciaId) -> <<create>> f : Factor -> FactorDAO.guardar(f)
        // Precondicion del CU: la competencia tiene que existir (y estar activa).
        // ------------------------------------------------------------------
        Competencia competencia = competenciaRepository.findById(competenciaId)
                .filter(Competencia::getActiva)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la competencia con id " + competenciaId));   // HTTP 404

        Factor guardado = factorRepository.save(
                new Factor(codigo, nombre, descripcion, nroOrden, competencia));

        // Diagrama: convertirAFactorDTO(f). Con este DTO la pantalla muestra el mensaje
        // "El factor Nombre_Factor se ha creado correctamente ¿Desea cargar otro?" (pasos 3 y 4).
        return aDTO(guardado);
    }

    /**
     * Quita espacios y pasa a mayusculas (Req. Especial del CU).
     * Devuelve null si el valor no se ingreso o quedo vacio, para que cuente como omision (flujo 2.A).
     */
    private String normalizar(String valor) {
        return Optional.ofNullable(valor)
                .map(String::trim)
                .filter(v -> !v.isEmpty())
                .map(v -> v.toUpperCase(Locale.ROOT))
                .orElse(null);
    }

    /** convertirAFactorDTO del diagrama: entidad -> DTO que se devuelve a la pantalla. */
    private FactorDTO aDTO(Factor f) {
        return new FactorDTO(
                f.getId(),
                f.getCodigo(),
                f.getNombre(),
                f.getDescripcion(),
                f.getCompetencia().getId(),
                f.getNroOrden());
    }
}
