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

@Component
public class OpcionRespuestaMapper {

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

    public List<OpcionRespuestaDTO> mapToDTO(List<OpcionRespuesta> entidades) {
        return entidades.stream()
                .map(this::mapToDTO)
                .toList();
    }
}
