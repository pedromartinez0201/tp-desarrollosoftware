package ar.utn.frsf.disenio.capital_humano.ia;

import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import java.util.List;

/**
 * CU033 paso 3: datos que se envían al servicio de IA: competencia, factor, sus descripciones
 * y las opciones de respuesta activas. También las preguntas que ya tiene el factor, para que
 * la IA no las repita (el alta las rechazaría por duplicadas, CU021 5.C).
 */
public record SolicitudPreguntaIA(
        String competencia,
        String descripcionCompetencia,
        String factor,
        String descripcionFactor,
        List<OpcionRespuestaDTO> opcionesRespuesta,
        List<String> preguntasExistentes
) {
}
