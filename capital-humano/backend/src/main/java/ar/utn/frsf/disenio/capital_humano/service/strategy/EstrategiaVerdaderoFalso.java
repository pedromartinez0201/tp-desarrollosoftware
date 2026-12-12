package ar.utn.frsf.disenio.capital_humano.service.strategy;

import ar.utn.frsf.disenio.capital_humano.dto.PreguntaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import ar.utn.frsf.disenio.capital_humano.model.TipoPregunta;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class EstrategiaVerdaderoFalso implements EstrategiaTipoPregunta {

    @Override
    public TipoPregunta getTipo() {
        return TipoPregunta.VERDADERO_FALSO;
    }

    @Override
    public boolean soportaPorDefecto(OpcionRespuesta opcionRespuesta) {
        return opcionRespuesta.getItems() != null && opcionRespuesta.getItems().size() == 2;
    }

    @Override
    public void validar(
            PreguntaDTO dto,
            OpcionRespuesta opcionRespuesta,
            Map<Long, Double> ponderacionesPorItemId) {
        if (opcionRespuesta.getItems().size() != 2) {
            throw new SolicitudInvalidaException(
                    "Una pregunta de tipo Verdadero/Falso debe tener exactamente 2 ítems de respuesta.");
        }
    }
}