package ar.utn.frsf.disenio.capital_humano.dto;

/** Origen de la autenticación de consultores: "LDAP" (perfil ldap activo) o "MOCK" (usuarios de desarrollo). */
public record EstadoAuthDTO(String origen) {
}
