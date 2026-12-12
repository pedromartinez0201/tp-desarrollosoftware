package ar.utn.frsf.disenio.capital_humano.service;

import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.mapper.OpcionRespuestaMapper;
import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import ar.utn.frsf.disenio.capital_humano.repository.OpcionRespuestaRepository;
import ar.utn.frsf.disenio.capital_humano.util.TextoUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * Servicio que implementa las reglas de negocio y validaciones para el alta
 * y consulta de Opciones de Respuesta (CU 029).
 *
 * @author Daniela Diaz
 * @version 1.0
 */
@Service
@Transactional(readOnly = true)
public class OpcionRespuestaService {

    private final OpcionRespuestaRepository opcionRespuestaRepository;
    private final OpcionRespuestaMapper opcionRespuestaMapper;

    public OpcionRespuestaService(
            OpcionRespuestaRepository opcionRespuestaRepository,
            OpcionRespuestaMapper opcionRespuestaMapper) {
        this.opcionRespuestaRepository = opcionRespuestaRepository;
        this.opcionRespuestaMapper = opcionRespuestaMapper;
    }

    // Método existente (conservado para compatibilidad con CU021 y otros componentes)
    public List<OpcionRespuestaDTO> listarActivas() {
        return opcionRespuestaMapper.mapToDTO(
                opcionRespuestaRepository.listarActivasConItems()
        );
    }

    /**
     * Busca opciones de respuesta activas cuyo nombre contenga el filtro indicado (CU 024).
     * Si el filtro está vacío o es nulo, retorna todas las opciones de respuesta activas.
     *
     * @param nombre texto opcional para filtrar las opciones de respuesta por nombre.
     * @return lista de {@link OpcionRespuestaDTO} que coinciden con el criterio de búsqueda.
     */
    public List<OpcionRespuestaDTO> buscar(String nombre) {
        String filtro = TextoUtil.normalizar(nombre);
        List<OpcionRespuesta> resultados = filtro.isEmpty()
                ? opcionRespuestaRepository.listarActivasConItems()
                : opcionRespuestaRepository.buscarActivasPorNombre(filtro);

        return opcionRespuestaMapper.mapToDTO(resultados);
    }

    /**
     * Valida las reglas de negocio del CU 029 (campos obligatorios, unicidad de nombre,
     * orden consecutivo desde 1 y descripciones únicas), normaliza los literales a mayúsculas
     * y registra una nueva opción de respuesta con sus ítems.
     *
     * @param dto datos de la opción de respuesta y su lista de ítems a dar de alta.
     * @return {@link OpcionRespuestaDTO} correspondiente a la opción de respuesta persistida.
     * @throws SolicitudInvalidaException si el DTO es nulo, faltan campos obligatorios (Flujo 2.A),
     *         el orden no es consecutivo (Flujo 2.C) o hay descripciones repetidas (Flujo 2.D).
     * @throws ConflictoException si ya existe una opción de respuesta activa con el mismo nombre (Flujo 2.B).
     */
    @Transactional
    public OpcionRespuestaDTO darAlta(OpcionRespuestaDTO dto) {
        if (dto == null) {
            throw new SolicitudInvalidaException(
                    "Los datos de la opción de respuesta son obligatorios.",
                    List.of());
        }

        // Flujo Alternativo 2.A: Validar campos obligatorios detallando TODAS las omisiones
        validarCamposObligatorios(dto);

        String nombre = normalizarMayusculas(dto.nombre());
        String descripcion = normalizarMayusculas(dto.descripcion());

        // Flujo Alternativo 2.B: El nombre ya existe entre las opciones activas
        if (opcionRespuestaRepository.existsByNombreIgnoreCaseAndActivaTrue(nombre)) {
            throw new ConflictoException(
                    "Ya existe una opción de respuesta con el nombre '" + nombre + "'.",
                    List.of());
        }

        // Flujo Alternativo 2.C: El orden de visualización no es consecutivo (1..N)
        validarOrdenConsecutivo(dto.items());

        // Flujo Alternativo 2.D: La descripción de opción está más de una vez
        validarDescripcionesUnicas(dto.items());

        // Flujo Principal (Paso 3): Registrar y retornar DTO
        OpcionRespuesta nuevaOpcion = opcionRespuestaMapper.toEntity(dto, nombre, descripcion);
        OpcionRespuesta guardada = opcionRespuestaRepository.save(nuevaOpcion);

        return opcionRespuestaMapper.mapToDTO(guardada);
    }

    /**
     * Verifica que los campos obligatorios de la opción de respuesta y de cada ítem
     * estén completos, acumulando todas las omisiones detectadas (Flujo Alternativo 2.A).
     *
     * @param dto datos de la opción de respuesta a validar.
     * @throws SolicitudInvalidaException si uno o más campos obligatorios fueron omitidos.
     */
    private void validarCamposObligatorios(OpcionRespuestaDTO dto) {
        List<String> faltantes = new ArrayList<>();

        if (normalizarMayusculas(dto.nombre()).isEmpty()) {
            faltantes.add("Nombre");
        }
        if (normalizarMayusculas(dto.descripcion()).isEmpty()) {
            faltantes.add("Descripción");
        }
        if (dto.items() == null || dto.items().isEmpty()) {
            faltantes.add("Lista de Opciones (debe cargar al menos una opción)");
        } else {
            for (int i = 0; i < dto.items().size(); i++) {
                ItemOpcionDTO item = dto.items().get(i);
                int fila = i + 1;
                if (item == null || item.orden() == null) {
                    faltantes.add("Orden de visualización en la opción #" + fila);
                }
                if (item == null || normalizarMayusculas(item.descripcion()).isEmpty()) {
                    faltantes.add("Descripción en la opción #" + fila);
                }
            }
        }

        if (!faltantes.isEmpty()) {
            throw new SolicitudInvalidaException(
                    "Debe completar todos los campos obligatorios:",
                    faltantes);
        }
    }

    /**
     * Verifica que los números de orden de visualización de los ítems formen una secuencia
     * consecutiva comenzando en 1 (1, 2, ..., N) sin saltos ni repetidos (Flujo Alternativo 2.C).
     *
     * @param items lista de ítems de la opción de respuesta a verificar.
     * @throws SolicitudInvalidaException si el orden de visualización no es consecutivo desde 1.
     */
    private void validarOrdenConsecutivo(List<ItemOpcionDTO> items) {
        List<Integer> ordenesOrdenados = items.stream()
                .map(ItemOpcionDTO::orden)
                .sorted()
                .toList();

        boolean esConsecutivo = IntStream.range(0, ordenesOrdenados.size())
                .allMatch(i -> ordenesOrdenados.get(i) == i + 1);

        if (!esConsecutivo) {
            throw new SolicitudInvalidaException(
                    "El orden de visualización de las opciones debe ser consecutivo comenzando en 1.",
                    List.of());
        }
    }

    /**
     * Verifica que no existan ítems con la misma descripción dentro de la misma
     * opción de respuesta, ignorando mayúsculas y espacios extremos (Flujo Alternativo 2.D).
     *
     * @param items lista de ítems de la opción de respuesta a verificar.
     * @throws SolicitudInvalidaException si existe al menos una descripción repetida en la lista.
     */
    private void validarDescripcionesUnicas(List<ItemOpcionDTO> items) {
        long cantidadUnicas = items.stream()
                .map(item -> normalizarMayusculas(item.descripcion()))
                .distinct()
                .count();

        if (cantidadUnicas < items.size()) {
            throw new SolicitudInvalidaException(
                    "La descripción de opción no puede estar repetida dentro de la misma Opción de Respuesta.",
                    List.of());
        }
    }

    /**
     * Normaliza una cadena de texto eliminando espacios excedentes y convirtiendo
     * todos sus caracteres a mayúsculas.
     *
     * @param valor cadena de texto a normalizar.
     * @return cadena normalizada en mayúsculas, o cadena vacía si el valor es nulo.
     */
    private String normalizarMayusculas(String valor) {
        return TextoUtil.normalizar(valor).toUpperCase(Locale.ROOT);
    }
}
