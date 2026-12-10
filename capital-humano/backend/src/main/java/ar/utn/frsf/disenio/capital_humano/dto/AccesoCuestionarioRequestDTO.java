package ar.utn.frsf.disenio.capital_humano.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccesoCuestionarioRequestDTO {
    private String tipoDocumento;
    private String numeroDocumento;
    private String clave;
}