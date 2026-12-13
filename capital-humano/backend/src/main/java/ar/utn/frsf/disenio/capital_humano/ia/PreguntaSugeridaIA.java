package ar.utn.frsf.disenio.capital_humano.ia;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * CU033 paso 4: lo que responde la IA. Es solo una sugerencia: GestorPregunta la valida
 * antes de devolverla a la pantalla y el Consultor la revisa antes de registrarla (CU021).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PreguntaSugeridaIA(
        String nombre,
        String enunciado,
        String descripcion,
        Long opcionRespuestaId,
        List<Ponderacion> ponderaciones
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ponderacion(Long itemId, Double ponderacion) {
    }
}
