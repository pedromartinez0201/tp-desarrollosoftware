package ar.utn.frsf.disenio.capital_humano.mapper;

import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import ar.utn.frsf.disenio.capital_humano.model.ItemOpcion;
import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import ar.utn.frsf.disenio.capital_humano.util.TextoUtil;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Componente encargado de transformar objetos entre DTOs y entidades del dominio
 * para Opciones de Respuesta e Ítems de Opción (CU 024 y CU 029).
 *
 * @author Daniela Diaz
 * @version 1.0
 */
@Component
public class OpcionRespuestaMapper {

    /**
     * Convierte un {@link OpcionRespuestaDTO} en una nueva entidad {@link OpcionRespuesta},
     * ordenando sus ítems por orden de visualización ascendente y normalizando sus descripciones a mayúsculas.
     *
     * @param dto DTO con los datos de entrada y la lista de ítems de la opción de respuesta.
     * @param nombreNorm nombre de la opción de respuesta normalizado en mayúsculas.
     * @param descNorm descripción de la opción de respuesta normalizada en mayúsculas.
     * @return entidad {@link OpcionRespuesta} lista para ser persistida.
     */
    public OpcionRespuesta toEntity(OpcionRespuestaDTO dto, String nombreNorm, String descNorm) {
        OpcionRespuesta entidad = new OpcionRespuesta();
        entidad.setNombre(nombreNorm);
        entidad.setDescripcion(descNorm);

        dto.items().stream()
                .sorted(Comparator.comparingInt(ItemOpcionDTO::orden))
                .forEach(itemDto -> {
                    ItemOpcion item = new ItemOpcion();
                    item.setOrden(itemDto.orden());
                    item.setDescripcion(TextoUtil.normalizar(itemDto.descripcion()).toUpperCase(Locale.ROOT));
                    entidad.agregarItem(item);
                });

        return entidad;
    }

    /**
     * Convierte una entidad {@link OpcionRespuesta} en su representación {@link OpcionRespuestaDTO},
     * ordenando sus ítems de forma ascendente por orden de visualización.
     *
     * @param entidad entidad {@link OpcionRespuesta} del dominio a transformar.
     * @return {@link OpcionRespuestaDTO} con los datos de la opción de respuesta y sus ítems.
     */
    public OpcionRespuestaDTO mapToDTO(OpcionRespuesta entidad) {
        List<ItemOpcionDTO> itemsDto = entidad.getItems().stream()
                .sorted(Comparator.comparingInt(ItemOpcion::getOrden))
                .map(item -> new ItemOpcionDTO(
                        item.getId(),
                        item.getOrden(),
                        item.getDescripcion(),
                        null // La ponderación se define por pregunta (CU021), no en el catálogo
                ))
                .toList();

        return new OpcionRespuestaDTO(
                entidad.getId(),
                entidad.getNombre(),
                entidad.getDescripcion(),
                itemsDto
        );
    }

    /**
     * Convierte una lista de entidades {@link OpcionRespuesta} en una lista de {@link OpcionRespuestaDTO}.
     *
     * @param entidades lista de entidades {@link OpcionRespuesta} a transformar.
     * @return lista de {@link OpcionRespuestaDTO} resultante.
     */
    public List<OpcionRespuestaDTO> mapToDTO(List<OpcionRespuesta> entidades) {
        return entidades.stream()
                .map(this::mapToDTO)
                .toList();
    }
}
