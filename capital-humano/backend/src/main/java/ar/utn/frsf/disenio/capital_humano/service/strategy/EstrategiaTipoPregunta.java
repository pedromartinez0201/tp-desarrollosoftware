package ar.utn.frsf.disenio.capital_humano.service.strategy;

import ar.utn.frsf.disenio.capital_humano.dto.PreguntaDTO;
import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import ar.utn.frsf.disenio.capital_humano.model.TipoPregunta;
import java.util.Map;

public interface EstrategiaTipoPregunta {

    /** Tipo de pregunta que representa esta estrategia. */
    TipoPregunta getTipo();

    /** Indica si esta estrategia aplica por defecto para la opción de respuesta dada. */
    boolean soportaPorDefecto(OpcionRespuesta opcionRespuesta);

    /** Valida las reglas particulares del tipo de pregunta al dar de alta o modificar. */
    void validar(
            PreguntaDTO dto,
            OpcionRespuesta opcionRespuesta,
            Map<Long, Double> ponderacionesPorItemId);
}