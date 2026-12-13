package ar.utn.frsf.disenio.capital_humano.service;

import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import ar.utn.frsf.disenio.capital_humano.dto.PreguntaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.CriterioBusquedaInvalidoException;
import ar.utn.frsf.disenio.capital_humano.exception.PreguntaNoEncontradaException;
import ar.utn.frsf.disenio.capital_humano.exception.RecursoNoEncontradoException;
import ar.utn.frsf.disenio.capital_humano.exception.ServicioIAException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.ia.GeneradorPreguntaIA;
import ar.utn.frsf.disenio.capital_humano.ia.PreguntaSugeridaIA;
import ar.utn.frsf.disenio.capital_humano.ia.SolicitudPreguntaIA;
import ar.utn.frsf.disenio.capital_humano.mapper.OpcionRespuestaMapper;
import ar.utn.frsf.disenio.capital_humano.mapper.PreguntaMapper;
import ar.utn.frsf.disenio.capital_humano.model.Competencia;
import ar.utn.frsf.disenio.capital_humano.model.Factor;
import ar.utn.frsf.disenio.capital_humano.model.ItemOpcion;
import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import ar.utn.frsf.disenio.capital_humano.model.Pregunta;
import ar.utn.frsf.disenio.capital_humano.model.RegistroAuditoria;
import ar.utn.frsf.disenio.capital_humano.model.TipoPregunta;
import ar.utn.frsf.disenio.capital_humano.repository.FactorRepository;
import ar.utn.frsf.disenio.capital_humano.repository.OpcionRespuestaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.PreguntaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.RegistroAuditoriaRepository;
import ar.utn.frsf.disenio.capital_humano.service.strategy.EstrategiaTipoPregunta;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PreguntaService {

    private static final int MAX_NOMBRE = 100;
    private static final int MAX_ENUNCIADO = 500;
    private static final int MAX_DESCRIPCION = 500;
    private static final double SUMA_PONDERACIONES_ESPERADA = 10.0;
    private static final double TOLERANCIA_PONDERACION = 1e-6;

    private final PreguntaRepository preguntaRepository;
    private final FactorRepository factorRepository;
    private final OpcionRespuestaRepository opcionRespuestaRepository;
    private final RegistroAuditoriaRepository registroAuditoriaRepository;
    private final PreguntaMapper preguntaMapper;
    private final List<EstrategiaTipoPregunta> estrategiasTipoPregunta;
    private final OpcionRespuestaMapper opcionRespuestaMapper;
    private final GeneradorPreguntaIA generadorPreguntaIA;

    public PreguntaService(
            PreguntaRepository preguntaRepository,
            FactorRepository factorRepository,
            OpcionRespuestaRepository opcionRespuestaRepository,
            RegistroAuditoriaRepository registroAuditoriaRepository,
            PreguntaMapper preguntaMapper,
            List<EstrategiaTipoPregunta> estrategiasTipoPregunta,
            OpcionRespuestaMapper opcionRespuestaMapper,
            GeneradorPreguntaIA generadorPreguntaIA) {
        this.preguntaRepository = preguntaRepository;
        this.factorRepository = factorRepository;
        this.opcionRespuestaRepository = opcionRespuestaRepository;
        this.registroAuditoriaRepository = registroAuditoriaRepository;
        this.preguntaMapper = preguntaMapper;
        this.estrategiasTipoPregunta = estrategiasTipoPregunta;
        this.opcionRespuestaMapper = opcionRespuestaMapper;
        this.generadorPreguntaIA = generadorPreguntaIA;
    }

    // CU 20 paso 3: exige al menos un criterio; la búsqueda es "contiene"
    public List<PreguntaDTO> buscarPreguntasPorFiltros(String competencia, String factor, String nombre) {
        String c = normalizar(competencia);
        String f = normalizar(factor);
        String n = normalizar(nombre);

        if (c.isEmpty() && f.isEmpty() && n.isEmpty()) {
            throw new CriterioBusquedaInvalidoException(
                    "Debe ingresar al menos un criterio de búsqueda (competencia, factor o nombre)");
        }
        return preguntaMapper.mapToDTO(preguntaRepository.buscarPreguntasPorFiltros(c, f, n));
    }

    public PreguntaDTO obtenerPorId(Long id) {
        Pregunta pregunta = preguntaRepository.findById(id)
                .orElseThrow(() -> new PreguntaNoEncontradaException(id));
        return preguntaMapper.mapToDTO(pregunta);
    }

    // CU021: Dar de alta Pregunta
    @Transactional
    public PreguntaDTO darAlta(PreguntaDTO dto) {
        if (dto == null) {
            throw new SolicitudInvalidaException("Los datos de la pregunta son obligatorios.");
        }

        // 5.A: Validar campos obligatorios (detallando todas las omisiones)
        List<String> faltantes = new ArrayList<>();
        if (dto.factorId() == null) {
            faltantes.add("Factor (y su Competencia asociada)");
        }
        String nombre = normalizarMayusculas(dto.nombre());
        if (nombre.isEmpty()) {
            faltantes.add("Nombre de Pregunta");
        }
        String enunciado = normalizarMayusculas(dto.enunciado());
        if (enunciado.isEmpty()) {
            faltantes.add("Pregunta");
        }
        if (dto.opcionRespuesta() == null || dto.opcionRespuesta().id() == null) {
            faltantes.add("Opción de Respuesta");
        } else {
            List<ItemOpcionDTO> itemsDto = dto.opcionRespuesta().items();
            if (itemsDto == null || itemsDto.isEmpty()
                    || itemsDto.stream().anyMatch(it -> it == null || it.ponderacion() == null)) {
                faltantes.add("Ponderación de todas las opciones de respuesta");
            }
        }

        if (!faltantes.isEmpty()) {
            throw new SolicitudInvalidaException(
                    "Debe completar todos los campos obligatorios:",
                    faltantes);
        }

        String descripcion = normalizarMayusculas(dto.descripcion());

        // 5.B: Validar longitudes máximas (detallando todos los campos excedidos)
        List<String> excedidos = new ArrayList<>();
        if (nombre.length() > MAX_NOMBRE) {
            excedidos.add("Nombre de Pregunta (máximo " + MAX_NOMBRE + " caracteres)");
        }
        if (enunciado.length() > MAX_ENUNCIADO) {
            excedidos.add("Pregunta (máximo " + MAX_ENUNCIADO + " caracteres)");
        }
        if (descripcion.length() > MAX_DESCRIPCION) {
            excedidos.add("Descripción (máximo " + MAX_DESCRIPCION + " caracteres)");
        }

        if (!excedidos.isEmpty()) {
            throw new SolicitudInvalidaException(
                    "Uno o más campos exceden su longitud máxima permitida:",
                    excedidos);
        }

        // Validar ponderaciones (>= 0 y suma == 10)
        Map<Long, Double> ponderacionesPorItemId = validarYExtraerPonderaciones(dto.opcionRespuesta().items());

        // Recuperar entidades asociadas
        Factor factor = factorRepository.findById(dto.factorId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el factor seleccionado."));

        OpcionRespuesta opcionRespuesta = opcionRespuestaRepository.findById(dto.opcionRespuesta().id())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la opción de respuesta seleccionada."));

        if (opcionRespuesta.getItems().size() != ponderacionesPorItemId.size()) {
            throw new SolicitudInvalidaException(
                    "Debe informar la ponderación para cada ítem de la opción de respuesta seleccionada.");
        }

        // 5.C.1 y 5.C.2: Validar existencia previa en el mismo factor
        if (preguntaRepository.existePorNombre(factor.getId(), nombre)) {
            throw new ConflictoException(
                    "Ya existe una pregunta con ese nombre para la competencia y factor seleccionados.",
                    List.of());
        }

        if (preguntaRepository.existePorEnunciado(factor.getId(), enunciado)) {
            throw new ConflictoException(
                    "Ya existe una pregunta con ese enunciado para la competencia y factor seleccionados.",
                    List.of());
        }

        // Crear y persistir la entidad Pregunta junto con sus PonderacionOpcion
        Pregunta pregunta = new Pregunta();
        pregunta.setFactor(factor);
        pregunta.setNombre(nombre);
        pregunta.setEnunciado(enunciado);
        pregunta.setDescripcion(descripcion.isEmpty() ? null : descripcion);
        pregunta.setOpcionRespuesta(opcionRespuesta);

        EstrategiaTipoPregunta estrategia = resolverEstrategia(dto.tipo(), opcionRespuesta);
        estrategia.validar(dto, opcionRespuesta, ponderacionesPorItemId);
        pregunta.setTipo(estrategia.getTipo());

        pregunta.setEliminado(false);

        for (ItemOpcion item : opcionRespuesta.getItems()) {
            Double ponderacion = ponderacionesPorItemId.get(item.getId());
            if (ponderacion == null) {
                throw new SolicitudInvalidaException(
                        "Falta la ponderación para la opción: " + item.getDescripcion());
            }
            pregunta.agregarPonderacion(item, ponderacion);
        }

        Pregunta guardada = preguntaRepository.save(pregunta);
        return preguntaMapper.mapToDTO(guardada);
    }

    // CU022: Modificar Pregunta
    @Transactional
    public PreguntaDTO modificar(Long id, PreguntaDTO dto) {
        if (dto == null) {
            throw new SolicitudInvalidaException("Los datos de la pregunta son obligatorios.");
        }

        Pregunta pregunta = preguntaRepository.findById(id)
                .orElseThrow(() -> new PreguntaNoEncontradaException(id));

        // 2.A: Validar campos obligatorios (Competencia y Factor son de solo lectura en CU022)
        List<String> faltantes = new ArrayList<>();
        String nombre = normalizarMayusculas(dto.nombre());
        if (nombre.isEmpty()) {
            faltantes.add("Nombre de Pregunta");
        }
        String enunciado = normalizarMayusculas(dto.enunciado());
        if (enunciado.isEmpty()) {
            faltantes.add("Pregunta");
        }
        if (dto.opcionRespuesta() == null || dto.opcionRespuesta().id() == null) {
            faltantes.add("Opción de Respuesta");
        } else {
            List<ItemOpcionDTO> itemsDto = dto.opcionRespuesta().items();
            if (itemsDto == null || itemsDto.isEmpty()
                    || itemsDto.stream().anyMatch(it -> it == null || it.ponderacion() == null)) {
                faltantes.add("Ponderación de todas las opciones de respuesta");
            }
        }

        if (!faltantes.isEmpty()) {
            throw new SolicitudInvalidaException(
                    "Debe completar todos los campos obligatorios:",
                    faltantes);
        }

        String descripcion = normalizarMayusculas(dto.descripcion());

        // 2.B: Validar longitudes máximas
        List<String> excedidos = new ArrayList<>();
        if (nombre.length() > MAX_NOMBRE) {
            excedidos.add("Nombre de Pregunta (máximo " + MAX_NOMBRE + " caracteres)");
        }
        if (enunciado.length() > MAX_ENUNCIADO) {
            excedidos.add("Pregunta (máximo " + MAX_ENUNCIADO + " caracteres)");
        }
        if (descripcion.length() > MAX_DESCRIPCION) {
            excedidos.add("Descripción (máximo " + MAX_DESCRIPCION + " caracteres)");
        }

        if (!excedidos.isEmpty()) {
            throw new SolicitudInvalidaException(
                    "Uno o más campos exceden su longitud máxima permitida:",
                    excedidos);
        }

        // Validar ponderaciones (>= 0 y suma == 10.0)
        Map<Long, Double> ponderacionesPorItemId = validarYExtraerPonderaciones(dto.opcionRespuesta().items());

        OpcionRespuesta opcionRespuesta = opcionRespuestaRepository.findById(dto.opcionRespuesta().id())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la opción de respuesta seleccionada."));

        if (opcionRespuesta.getItems().size() != ponderacionesPorItemId.size()) {
            throw new SolicitudInvalidaException(
                    "Debe informar la ponderación para cada ítem de la opción de respuesta seleccionada.");
        }

        // 2.C: Validar existencia previa en el mismo factor excluyendo esta pregunta
        Long factorIdActual = pregunta.getFactor().getId();
        if (preguntaRepository.existePorNombreExcluyendoId(factorIdActual, nombre, id)) {
            throw new ConflictoException(
                    "Ya existe una pregunta con ese nombre para la competencia y factor seleccionados.",
                    List.of());
        }

        if (preguntaRepository.existePorEnunciadoExcluyendoId(factorIdActual, enunciado, id)) {
            throw new ConflictoException(
                    "Ya existe una pregunta con ese enunciado para la competencia y factor seleccionados.",
                    List.of());
        }

        // Actualizar atributos editables de la pregunta
        pregunta.setNombre(nombre);
        pregunta.setEnunciado(enunciado);
        pregunta.setDescripcion(descripcion.isEmpty() ? null : descripcion);
        pregunta.setOpcionRespuesta(opcionRespuesta);

        EstrategiaTipoPregunta estrategia = resolverEstrategia(dto.tipo(), opcionRespuesta);
        estrategia.validar(dto, opcionRespuesta, ponderacionesPorItemId);
        pregunta.setTipo(estrategia.getTipo());

        // Reemplazar ponderaciones respetando orphanRemoval = true
        pregunta.getPonderaciones().clear();
        for (ItemOpcion item : opcionRespuesta.getItems()) {
            Double ponderacion = ponderacionesPorItemId.get(item.getId());
            if (ponderacion == null) {
                throw new SolicitudInvalidaException(
                        "Falta la ponderación para la opción: " + item.getDescripcion());
            }
            pregunta.agregarPonderacion(item, ponderacion);
        }

        Pregunta actualizada = preguntaRepository.save(pregunta);
        return preguntaMapper.mapToDTO(actualizada);
    }

    private Map<Long, Double> validarYExtraerPonderaciones(List<ItemOpcionDTO> itemsDto) {
        double suma = 0.0;
        Map<Long, Double> ponderacionesPorItemId = new HashMap<>();
        for (ItemOpcionDTO itemDto : itemsDto) {
            Double valor = itemDto.ponderacion();
            if (valor == null || valor.isNaN() || valor.isInfinite() || valor < 0.0) {
                throw new SolicitudInvalidaException(
                        "Las ponderaciones deben sumar 10 puntos y ser mayores o iguales a 0.");
            }
            suma += valor;
            if (itemDto.id() != null) {
                ponderacionesPorItemId.put(itemDto.id(), valor);
            }
        }

        if (Math.abs(suma - SUMA_PONDERACIONES_ESPERADA) > TOLERANCIA_PONDERACION) {
            throw new SolicitudInvalidaException(
                    "Las ponderaciones deben sumar 10 puntos y ser mayores o iguales a 0.");
        }
        return ponderacionesPorItemId;
    }

    // CU033: Generar pregunta con IA (incluido desde CU021 1.A). No registra nada: devuelve una
    // sugerencia que se carga en la pantalla de alta para que el Consultor la revise (CU033 paso 5).
    public PreguntaDTO generarPreguntaConIA(Long competenciaId, Long factorId) {
        // 2.A: detallar todas las omisiones
        List<String> faltantes = new ArrayList<>();
        if (competenciaId == null) {
            faltantes.add("Competencia");
        }
        if (factorId == null) {
            faltantes.add("Factor");
        }
        if (!faltantes.isEmpty()) {
            throw new SolicitudInvalidaException("Debe completar todos los campos obligatorios:", faltantes);
        }

        Factor factor = factorRepository.findById(factorId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el factor seleccionado."));
        Competencia competencia = factor.getCompetencia();
        if (!competencia.getId().equals(competenciaId)) {
            throw new SolicitudInvalidaException(
                    "El factor seleccionado no pertenece a la competencia seleccionada.");
        }

        List<OpcionRespuesta> opciones = opcionRespuestaRepository.listarActivasConItems();
        if (opciones.isEmpty()) {
            throw new SolicitudInvalidaException(
                    "No hay opciones de respuesta activas para asignarle a la pregunta.");
        }

        List<String> existentes = preguntaRepository.findByFactorIdOrderByNombreAsc(factorId).stream()
                .map(p -> p.getNombre() + ": " + p.getEnunciado())
                .toList();

        // Paso 3: invocar al servicio externo de IA (4.A: ServicioIAException -> HTTP 503)
        PreguntaSugeridaIA sugerida = generadorPreguntaIA.generar(new SolicitudPreguntaIA(
                competencia.getNombre(),
                competencia.getDescripcion(),
                factor.getNombre(),
                factor.getDescripcion(),
                opcionRespuestaMapper.mapToDTO(opciones),
                existentes));

        // Paso 4: lo que responde la IA se valida antes de cargarlo en la pantalla
        if (sugerida == null || normalizar(sugerida.nombre()).isEmpty()
                || normalizar(sugerida.enunciado()).isEmpty()) {
            throw new ServicioIAException("la respuesta no incluye el nombre y el enunciado de la pregunta");
        }

        String descripcion = recortar(normalizarMayusculas(sugerida.descripcion()), MAX_DESCRIPCION);
        OpcionRespuesta opcion = opciones.stream()
                .filter(o -> o.getId().equals(sugerida.opcionRespuestaId()))
                .findFirst()
                .orElse(null);

        return new PreguntaDTO(
                null,
                factor.getId(),
                factor.getNombre(),
                competencia.getNombre(),
                recortar(normalizarMayusculas(sugerida.nombre()), MAX_NOMBRE),
                recortar(normalizarMayusculas(sugerida.enunciado()), MAX_ENUNCIADO),
                descripcion.isEmpty() ? null : descripcion,
                opcion == null ? null : resolverEstrategia(null, opcion).getTipo(),
                opcion == null ? null : conPonderacionesSugeridas(
                        opcionRespuestaMapper.mapToDTO(opcion), sugerida.ponderaciones()));
    }

    /**
     * Copia la opción con las ponderaciones de la IA solo si cumplen la regla del CU021
     * (una por ítem, todas >= 0 y que sumen 10). Si no, quedan vacías para que las cargue el Consultor.
     */
    private OpcionRespuestaDTO conPonderacionesSugeridas(
            OpcionRespuestaDTO opcion, List<PreguntaSugeridaIA.Ponderacion> sugeridas) {
        Map<Long, Double> porItem = new HashMap<>();
        if (sugeridas != null) {
            sugeridas.stream()
                    .filter(Objects::nonNull)
                    .filter(p -> p.itemId() != null && p.ponderacion() != null)
                    .forEach(p -> porItem.put(p.itemId(), p.ponderacion()));
        }

        double suma = 0.0;
        boolean validas = true;
        for (ItemOpcionDTO item : opcion.items()) {
            Double valor = porItem.get(item.id());
            if (valor == null || valor.isNaN() || valor.isInfinite() || valor < 0.0) {
                validas = false;
                break;
            }
            suma += valor;
        }
        validas = validas && Math.abs(suma - SUMA_PONDERACIONES_ESPERADA) <= TOLERANCIA_PONDERACION;

        boolean usarSugeridas = validas;
        List<ItemOpcionDTO> items = opcion.items().stream()
                .map(it -> new ItemOpcionDTO(
                        it.id(), it.orden(), it.descripcion(),
                        usarSugeridas ? porItem.get(it.id()) : null))
                .toList();
        return new OpcionRespuestaDTO(opcion.id(), opcion.nombre(), opcion.descripcion(), items);
    }

    private static String recortar(String valor, int maximo) {
        return valor.length() <= maximo ? valor : valor.substring(0, maximo).trim();
    }

    // Baja lógica (CU023): El DELETE se convierte en UPDATE eliminado = true por @SQLDelete
    @Transactional
    public void darBaja(Long id) {
        darBaja(id, null);
    }

    @Transactional
    public void darBaja(Long id, String usuario) {
        Pregunta pregunta = preguntaRepository.findById(id)
                .orElseThrow(() -> new PreguntaNoEncontradaException(id));

        Long preguntaId = pregunta.getId();
        String detalle = pregunta.getFactor() != null
                ? pregunta.getFactor().getNombre() + " - " + pregunta.getNombre()
                : pregunta.getNombre();

        preguntaRepository.delete(pregunta);

        String actor = (usuario == null || usuario.isBlank()) ? "Consultor" : usuario.trim();
        registroAuditoriaRepository.save(RegistroAuditoria.builder()
                .accion("BAJA_LOGICA")
                .entidad("PREGUNTA")
                .entidadId(preguntaId)
                .detalle(detalle)
                .usuario(actor)
                .fechaHora(LocalDateTime.now())
                .build());
    }

    private EstrategiaTipoPregunta resolverEstrategia(TipoPregunta tipoDto, OpcionRespuesta opcion) {
        if (tipoDto != null) {
            return estrategiasTipoPregunta.stream()
                    .filter(e -> e.getTipo() == tipoDto)
                    .findFirst()
                    .orElseThrow(() -> new SolicitudInvalidaException(
                            "No existe estrategia configurada para el tipo de pregunta: " + tipoDto));
        }
        return estrategiasTipoPregunta.stream()
                .filter(e -> e.soportaPorDefecto(opcion))
                .findFirst()
                .orElseThrow(() -> new SolicitudInvalidaException(
                        "No se pudo determinar un tipo de pregunta válido para la opción seleccionada."));
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String normalizarMayusculas(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT);
    }
}