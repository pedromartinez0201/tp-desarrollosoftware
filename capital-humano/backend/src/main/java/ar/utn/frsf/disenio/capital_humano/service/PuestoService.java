package ar.utn.frsf.disenio.capital_humano.service;

import ar.utn.frsf.disenio.capital_humano.config.CuestionarioProperties;
import ar.utn.frsf.disenio.capital_humano.dto.PuestoCompetenciasDTO;
import ar.utn.frsf.disenio.capital_humano.dto.PuestoDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.RecursoNoEncontradoException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.mapper.PuestoMapper;
import ar.utn.frsf.disenio.capital_humano.model.Competencia;
import ar.utn.frsf.disenio.capital_humano.model.Puesto;
import ar.utn.frsf.disenio.capital_humano.model.PuestoCompetencia;
import ar.utn.frsf.disenio.capital_humano.model.RegistroAuditoria;
import ar.utn.frsf.disenio.capital_humano.repository.CompetenciaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.EvaluacionRepository;
import ar.utn.frsf.disenio.capital_humano.repository.PreguntaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.PuestoCompetenciaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.PuestoRepository;
import ar.utn.frsf.disenio.capital_humano.repository.RegistroAuditoriaRepository;
import ar.utn.frsf.disenio.capital_humano.util.TextoUtil;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PuestoService {

    private static final int MAX_CODIGO = 255;
    private static final int MAX_NOMBRE = 255;
    private static final int MAX_EMPRESA = 255;
    private static final int MAX_DESCRIPCION = 500;

    private final PuestoRepository puestoRepository;
    private final PuestoCompetenciaRepository puestoCompetenciaRepository;
    private final CompetenciaRepository competenciaRepository;
    private final PreguntaRepository preguntaRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final RegistroAuditoriaRepository registroAuditoriaRepository;
    private final CuestionarioProperties parametros;
    private final PuestoMapper puestoMapper;

    /** Con los tres filtros vacíos devuelve todos los puestos (carga automática de los desplegables). */
    public List<PuestoDTO> buscar(String codigo, String nombre, String empresa) {
        List<Puesto> puestos = puestoRepository.buscarPorFiltros(
                TextoUtil.normalizar(codigo), TextoUtil.normalizar(nombre), TextoUtil.normalizar(empresa));
        return puestoMapper.mapToDTO(puestos);
    }

    /**
     * CU009 - Dar de alta Puesto o función.
     */
    @Transactional
    public PuestoDTO darAlta(PuestoDTO dto) {
        if (dto == null) {
            throw new SolicitudInvalidaException("Los datos del puesto son obligatorios.");
        }

        String codigo = normalizarMayusculas(dto.getCodigo());
        String nombre = normalizarMayusculas(dto.getNombre());
        String descripcion = normalizarMayusculas(dto.getDescripcion());
        String empresa = normalizarMayusculas(dto.getEmpresa());
        List<PuestoDTO.CompetenciaPuestoDTO> items = dto.getCompetencias();

        // Flujo alternativo 2.A: detallar TODAS las omisiones e inconsistencias juntas
        List<String> errores = new ArrayList<>();
        if (codigo.isEmpty()) {
            errores.add("El código del puesto es obligatorio.");
        }
        if (nombre.isEmpty()) {
            errores.add("El nombre del puesto es obligatorio.");
        }
        if (descripcion.isEmpty()) {
            errores.add("La descripción del puesto es obligatoria.");
        }
        if (empresa.isEmpty()) {
            errores.add("La empresa es obligatoria.");
        }
        if (items == null || items.isEmpty()) {
            errores.add("Debe agregar al menos una competencia con su ponderación.");
        } else {
            Set<Long> idsVistos = new HashSet<>();
            for (int i = 0; i < items.size(); i++) {
                PuestoDTO.CompetenciaPuestoDTO item = items.get(i);
                int fila = i + 1;
                if (item == null || item.getCompetenciaId() == null) {
                    errores.add("Fila " + fila + ": debe seleccionar una competencia.");
                } else if (!idsVistos.add(item.getCompetenciaId())) {
                    errores.add("Cada competencia puede existir una sola vez para cada puesto.");
                }

                Integer ponderacion = item != null ? item.getPonderacion() : null;
                if (ponderacion == null || ponderacion < 0 || ponderacion > 10) {
                    errores.add("Fila " + fila + ": la ponderación debe ser un valor entre 0 y 10.");
                }
            }
        }

        if (!errores.isEmpty()) {
            throw new SolicitudInvalidaException(
                    "No se pudo registrar el puesto. Revise los siguientes puntos:", errores);
        }

        // Validación de longitudes máximas de columnas en BD
        List<String> excedidos = new ArrayList<>();
        if (codigo.length() > MAX_CODIGO) {
            excedidos.add("Código (máximo " + MAX_CODIGO + " caracteres)");
        }
        if (nombre.length() > MAX_NOMBRE) {
            excedidos.add("Nombre del Puesto (máximo " + MAX_NOMBRE + " caracteres)");
        }
        if (empresa.length() > MAX_EMPRESA) {
            excedidos.add("Empresa (máximo " + MAX_EMPRESA + " caracteres)");
        }
        if (descripcion.length() > MAX_DESCRIPCION) {
            excedidos.add("Descripción (máximo " + MAX_DESCRIPCION + " caracteres)");
        }

        if (!excedidos.isEmpty()) {
            throw new SolicitudInvalidaException(
                    "Uno o más campos exceden su longitud máxima permitida:", excedidos);
        }

        // Flujo alternativo 2.B: código y/o nombre ya existen
        List<String> conflictos = new ArrayList<>();
        if (puestoRepository.existsByCodigoIgnoreCase(codigo)) {
            conflictos.add("Ya existe un puesto registrado con el código '" + codigo + "'.");
        }
        if (puestoRepository.existsByNombreIgnoreCaseAndEliminadoFalse(nombre)) {
            conflictos.add("Ya existe un puesto activo con el nombre '" + nombre + "'.");
        }
        if (!conflictos.isEmpty()) {
            throw new ConflictoException("El código y/o nombre del puesto ya existen.", conflictos);
        }

        Puesto puesto = Puesto.builder()
                .codigo(codigo)
                .nombre(nombre)
                .descripcion(descripcion)
                .empresa(empresa)
                .eliminado(false)
                .build();

        for (PuestoDTO.CompetenciaPuestoDTO item : items) {
            Competencia competencia = competenciaRepository.findById(item.getCompetenciaId())
                    .filter(c -> Boolean.TRUE.equals(c.getActiva()))
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "No existe una competencia activa con id " + item.getCompetenciaId()));
            puesto.agregarCompetenciaRequerida(competencia, item.getPonderacion());
        }

        Puesto guardado = puestoRepository.save(puesto);
        return puestoMapper.mapToDTO(guardado);
    }

    /**
     * CU011 - Dar de baja un Puesto o función.
     */
    @Transactional
    public void darBaja(Long id, String usuario) {
        Puesto puesto = puestoRepository.findByIdAndEliminadoFalse(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el puesto con id " + id));

        // Flujo alternativo 2.A: constata que no tenga evaluaciones asociadas
        if (evaluacionRepository.existsByPuestoId(id)) {
            throw new ConflictoException(
                    "El puesto " + puesto.getNombre() + " está siendo usado en la base de datos y no puede eliminarse",
                    List.of());
        }

        // Paso 3: baja lógica + registro de auditoría en la misma transacción
        puesto.setEliminado(true);
        puestoRepository.save(puesto);

        String actor = (usuario == null || usuario.isBlank()) ? "Consultor" : usuario.trim();
        registroAuditoriaRepository.save(RegistroAuditoria.builder()
                .accion("BAJA_LOGICA")
                .entidad("PUESTO")
                .entidadId(puesto.getId())
                .detalle(puesto.getCodigo() + " - " + puesto.getNombre())
                .usuario(actor)
                .fechaHora(LocalDateTime.now())
                .build());
    }

    /**
     * CU025 pasos 9 y 9.A: competencias requeridas por el puesto con su ponderación, indicando cuáles
     * son evaluables (al menos un factor con las preguntas necesarias para armar un cuestionario).
     */
    public PuestoCompetenciasDTO obtenerCompetenciasConFactores(Long puestoId) {
        Puesto puesto = puestoRepository.findByIdAndEliminadoFalse(puestoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el puesto con id " + puestoId));

        List<PuestoCompetencia> requeridas = puestoCompetenciaRepository.buscarPorPuesto(puestoId);
        Set<Long> evaluables = new HashSet<>();
        if (!requeridas.isEmpty()) {
            List<Long> competenciaIds = requeridas.stream().map(pc -> pc.getCompetencia().getId()).toList();
            evaluables.addAll(preguntaRepository.competenciasConFactoresEvaluables(
                    competenciaIds, parametros.getCantidadPreguntasPorFactor()));
        }
        return puestoMapper.mapToDTO(puesto, requeridas, evaluables);
    }

    private String normalizarMayusculas(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}