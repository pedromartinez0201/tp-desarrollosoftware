package ar.utn.frsf.disenio.capital_humano.service.ldap;

import java.util.Optional;

/**
 * Puerto de autenticación contra el directorio de la organización (CU001 paso 5).
 * Implementaciones: LdapAuthServiceImpl (perfil "ldap") y MockLdapAuthService (resto de los perfiles).
 */
public interface LdapAuthService {

    /** Vacío si el usuario no existe o la contraseña no corresponde. Lanza ServicioAutenticacionNoDisponibleException si el LDAP no responde. */
    Optional<UsuarioLdap> autenticar(String usuario, String password);
}