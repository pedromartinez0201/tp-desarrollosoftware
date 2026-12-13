package ar.utn.frsf.disenio.capital_humano.service;

import ar.utn.frsf.disenio.capital_humano.dto.CompetenciaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.RecursoNoEncontradoException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.model.Competencia;
import ar.utn.frsf.disenio.capital_humano.model.RegistroAuditoria;
import ar.utn.frsf.disenio.capital_humano.repository.CompetenciaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.FactorRepository;
import ar.utn.frsf.disenio.capital_humano.repository.PuestoCompetenciaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.RegistroAuditoriaRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * GestorCompetencia del diseño: logica de negocio de las competencias.
 *
 * Relacion con el diagrama de secuencia del CU013 (diagramas/CU013 - DarAltaCompetencia.puml):
 *   - UI_AltaCompetencia  -> pantalla del frontend (o el POST /api/competencias)
 *   - GestorCompetencia   -> esta clase
 *   - CompetenciaDAO      -> CompetenciaRepository
 */
@Service
public class CompetenciaService {

    /** CompetenciaDAO del diseño. */
    private final CompetenciaRepository competenciaRepository;
    private final FactorRepository factorRepository;
    private final PuestoCompetenciaRepository puestoCompetenciaRepository;
    private final RegistroAuditoriaRepository registroAuditoriaRepository;

    public CompetenciaService(
            CompetenciaRepository competenciaRepository,
            FactorRepository factorRepository,
            PuestoCompetenciaRepository puestoCompetenciaRepository,
            RegistroAuditoriaRepository registroAuditoriaRepository) {
        this.competenciaRepository = competenciaRepository;
        this.factorRepository = factorRepository;
        this.puestoCompetenciaRepository = puestoCompetenciaRepository;
        this.registroAuditoriaRepository = registroAuditoriaRepository;
    }

    /**
     * Lista las competencias activas ordenadas por nombre.
     * La usan los combos de competencia (CU017 - Dar de alta Factor y CU021 - Dar de alta Pregunta).
     */
    @Transactional(readOnly = true)
    public List<CompetenciaDTO> listarTodas() {
        return competenciaRepository.findByActivaTrueOrderByNombreAsc().stream()
                .map(this::aDTO)
                .toList();
    }

    /**
     * CU012 - Gestionar Competencias (búsqueda por nombre).
     * Si el filtro llega vacío o nulo, retorna todas las competencias activas ordenadas por nombre.
     */
    @Transactional(readOnly = true)
    public List<CompetenciaDTO> buscar(String nombre) {
        String filtro = normalizar(nombre);
        if (filtro == null) {
            return listarTodas();
        }
        return competenciaRepository
                .findByActivaTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(filtro)
                .stream()
                .map(this::aDTO)
                .toList();
    }

    /**
     * CU013 - Dar de alta Competencia.
     *
     * Corresponde al mensaje darAlta(competenciaDTO) del diagrama de secuencia.
     * Se ejecuta cuando el actor presiona "Aceptar" (paso 2 del flujo principal).
     * Los pasos 1 (mostrar la pantalla), 4 y 5 ("¿Desea cargar otra?" SI/NO) son de la pantalla.
     *
     * @param dto codigo, nombre y descripcion ingresados por el consultor
     * @return la competencia creada, con su id (paso 3)
     * @throws SolicitudInvalidaException si faltan datos obligatorios (flujo 2.A); detalla TODAS las omisiones
     * @throws ConflictoException         si el codigo y/o el nombre ya existen (flujo 2.B)
     */
    @Transactional
    public CompetenciaDTO darAlta(CompetenciaDTO dto) {

        // ------------------------------------------------------------------
        // Paso 2: el actor ingresa los datos y presiona "Aceptar".
        // Req. Especial: los datos literales se guardan SIEMPRE en mayusculas.
        // ------------------------------------------------------------------
        String codigo = normalizar(dto == null ? null : dto.codigo());
        String nombre = normalizar(dto == null ? null : dto.nombre());
        String descripcion = normalizar(dto == null ? null : dto.descripcion());

        // ------------------------------------------------------------------
        // Flujo 2.A: el actor NO ingresa TODOS los datos.
        // Diagrama: omisiones = validarObligatorios(competenciaDTO)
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
        if (!omisiones.isEmpty()) {
            // 2.A.1: la pantalla muestra todas las omisiones -> 2.A.2: el CU vuelve al paso 2 (HTTP 400)
            throw new SolicitudInvalidaException("Faltan datos obligatorios", omisiones);
        }

        // ------------------------------------------------------------------
        // Flujo 2.B: el codigo y/o nombre ya existen.
        // Diagrama: CompetenciaDAO.existePorCodigoONombre(codigo, nombre)
        // ------------------------------------------------------------------
        if (competenciaRepository.existsByCodigoIgnoreCaseOrNombreIgnoreCase(codigo, nombre)) {
            // 2.B.1: el sistema avisa de tal situacion -> 2.B.2: el CU vuelve al paso 2 (HTTP 409)
            throw new ConflictoException(
                    "Ya existe una competencia con ese código y/o nombre",
                    List.of("Código: " + codigo, "Nombre: " + nombre));
        }

        // ------------------------------------------------------------------
        // Paso 3: el sistema registra la competencia.
        // Diagrama: <<create>> c : Competencia  ->  CompetenciaDAO.guardar(c)
        // ------------------------------------------------------------------
        Competencia guardada = competenciaRepository.save(new Competencia(codigo, nombre, descripcion));

        // Diagrama: convertirACompetenciaDTO(c). Con este DTO la pantalla muestra el mensaje
        // "La competencia Nombre se ha creado correctamente ¿Desea cargar otra?" (pasos 3 y 4).
        return aDTO(guardada);
    }

    /**
     * CU015 - Dar de baja Competencia.
     */
    @Transactional
    public void darBaja(Long id, String usuario) {
        Competencia competencia = competenciaRepository.findByIdAndActivaTrue(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la competencia con id " + id));

        // Flujo alternativo 2.A: no debe tener factores asociados ni estar asociada a un puesto
        boolean tieneFactores = factorRepository.existsByCompetenciaIdAndActivoTrue(id);
        boolean asociadaAPuesto = puestoCompetenciaRepository.existsByCompetenciaIdAndPuestoEliminadoFalse(id);
        if (tieneFactores || asociadaAPuesto) {
            throw new ConflictoException(
                    "La competencia " + competencia.getNombre()
                            + " está siendo usada en la base de datos y no puede eliminarse",
                    List.of());
        }

        // Paso 3: baja lógica + registro de auditoría
        competencia.setActiva(false);
        competenciaRepository.save(competencia);

        String actor = (usuario == null || usuario.isBlank()) ? "Consultor" : usuario.trim();
        registroAuditoriaRepository.save(RegistroAuditoria.builder()
                .accion("BAJA_LOGICA")
                .entidad("COMPETENCIA")
                .entidadId(competencia.getId())
                .detalle(competencia.getCodigo() + " - " + competencia.getNombre())
                .usuario(actor)
                .fechaHora(LocalDateTime.now())
                .build());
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

    /** convertirACompetenciaDTO del diagrama: entidad -> DTO que se devuelve a la pantalla. */
    private CompetenciaDTO aDTO(Competencia c) {
        return new CompetenciaDTO(c.getId(), c.getCodigo(), c.getNombre(), c.getDescripcion());
    }
}