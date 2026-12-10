package ar.utn.frsf.disenio.capital_humano.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Parámetros del LDAP real (perfil "ldap") y de los usuarios del mock (resto de los perfiles). */
@Component
@ConfigurationProperties(prefix = "capitalhumano.ldap")
@Getter
@Setter
public class LdapProperties {

    private String url = "ldap://localhost:389";
    private String base = "dc=capitalhumano,dc=local";
    /** Cuenta con permiso de lectura para buscar al usuario antes de hacer el bind con su contraseña. */
    private String managerDn = "cn=admin,dc=capitalhumano,dc=local";
    private String managerPassword = "admin";
    /** Relativa a "base". */
    private String userSearchBase = "ou=consultores";
    private String userAttribute = "uid";

    private Mock mock = new Mock();

    @Getter
    @Setter
    public static class Mock {
        private List<UsuarioMock> usuarios = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class UsuarioMock {
        private String usuario;
        private String password;
        private String nombre;
    }
}