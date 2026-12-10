package ar.utn.frsf.disenio.capital_humano.exception;

/** Credenciales o datos de acceso inválidos (HTTP 401). El mensaje es el que define el CU001. */
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}