package ar.utn.frsf.disenio.capital_humano.ia;

import ar.utn.frsf.disenio.capital_humano.exception.ServicioIAException;

/**
 * CU033: servicio externo que redacta una pregunta. Hay dos implementaciones (patrón Strategy):
 * <ul>
 *   <li>{@link GeneradorPreguntaApiIA}: llama a una IA real con una API compatible con OpenAI.</li>
 *   <li>{@link GeneradorPreguntaSimulado}: arma una pregunta fija, para tests o si no hay API key.</li>
 * </ul>
 * La elección se hace en {@link ar.utn.frsf.disenio.capital_humano.config.IaConfig}.
 */
public interface GeneradorPreguntaIA {

    /** @throws ServicioIAException si no se pudo obtener una respuesta (CU033 4.A) */
    PreguntaSugeridaIA generar(SolicitudPreguntaIA solicitud);
}
