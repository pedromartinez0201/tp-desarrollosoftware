package ar.utn.frsf.disenio.capital_humano.exception;

/** El servidor LDAP no responde (HTTP 503). No es lo mismo que credenciales inválidas. */
public class ServicioAutenticacionNoDisponibleException extends RuntimeException {
    public ServicioAutenticacionNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}