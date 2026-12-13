package ar.utn.frsf.disenio.capital_humano.exception;

/**
 * CU033 4.A: no se pudo obtener una pregunta del servicio externo de IA
 * (sin conexión, tiempo agotado, error del proveedor o respuesta inválida). Se responde HTTP 503.
 */
public class ServicioIAException extends RuntimeException {

    /** Mensaje que pide el enunciado para el flujo 4.A. */
    public static final String MENSAJE =
            "Ocurrió un error al comunicarse con el servicio de IA. Intente nuevamente más tarde";

    public ServicioIAException(String causa) {
        super(MENSAJE + " (" + causa + ")");
    }

    public ServicioIAException(String causa, Throwable origen) {
        super(MENSAJE + " (" + causa + ")", origen);
    }
}
