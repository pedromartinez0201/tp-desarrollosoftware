package ar.utn.frsf.disenio.capital_humano.service.strategy;

import ar.utn.frsf.disenio.capital_humano.dto.PreguntaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import ar.utn.frsf.disenio.capital_humano.model.TipoPregunta;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class EstrategiaOpcionMultiple implements EstrategiaTipoPregunta {

    @Override
    public TipoPregunta getTipo() {
        return TipoPregunta.OPCION_MULTIPLE;
    }

    @Override
    public boolean soportaPorDefecto(OpcionRespuesta opcionRespuesta) {
        // Solo se selecciona si viene explícita en el DTO; por defecto 2 -> V/F y >2 -> ESCALA
        return false;
    }

    @Override
    public void validar(
            PreguntaDTO dto,
            OpcionRespuesta opcionRespuesta,
            Map<Long, Double> ponderacionesPorItemId) {
        if (opcionRespuesta.getItems().size() < 2) {
            throw new SolicitudInvalidaException(
                    "Una pregunta de Opción Múltiple debe tener al menos 2 ítems de respuesta.");
        }
        boolean tieneAlgunaPositiva = ponderacionesPorItemId.values().stream().anyMatch(p -> p > 0.0);
        if (!tieneAlgunaPositiva) {
            throw new SolicitudInvalidaException(
                    "Una pregunta de Opción Múltiple debe tener al menos una opción con ponderación mayor a 0.");
        }
    }
}