package ar.utn.frsf.disenio.capital_humano.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticaImportacionDTO {
    private int candidatosCreados;
    private int candidatosActualizados;
    private int candidatosEliminados;
}