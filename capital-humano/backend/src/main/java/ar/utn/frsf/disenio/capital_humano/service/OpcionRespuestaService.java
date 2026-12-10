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

    // CU024: Búsqueda por nombre ("contiene"); si está vacío retorna todas las activas
    public List<OpcionRespuestaDTO> buscar(String nombre) {
        String filtro = TextoUtil.normalizar(nombre);
        List<OpcionRespuesta> resultados = filtro.isEmpty()
                ? opcionRespuestaRepository.listarActivasConItems()
                : opcionRespuestaRepository.buscarActivasPorNombre(filtro);

        return opcionRespuestaMapper.mapToDTO(resultados);
    }

    // CU029: Dar de alta Opción de Respuesta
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

    private String normalizarMayusculas(String valor) {
        return TextoUtil.normalizar(valor).toUpperCase(Locale.ROOT);
    }
}
