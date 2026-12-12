package ar.utn.frsf.disenio.capital_humano.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PuestoDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String empresa;
    private Integer cantidadCandidatos;
    private Integer evaluacionesCompletas;
    private List<CompetenciaPuestoDTO> competencias;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CompetenciaPuestoDTO {
        private Long competenciaId;
        private Integer ponderacion;
    }
}