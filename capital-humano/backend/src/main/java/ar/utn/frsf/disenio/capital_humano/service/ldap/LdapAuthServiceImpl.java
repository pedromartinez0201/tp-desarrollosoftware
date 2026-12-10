package ar.utn.frsf.disenio.capital_humano.service.ldap;

import ar.utn.frsf.disenio.capital_humano.config.LdapProperties;
import ar.utn.frsf.disenio.capital_humano.exception.ServicioAutenticacionNoDisponibleException;
import java.util.List;
import java.util.Optional;
import javax.naming.directory.Attribute;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.ldap.AuthenticationException;
import org.springframework.ldap.CommunicationException;
import org.springframework.ldap.NamingException;
import org.springframework.ldap.ServiceUnavailableException;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.stereotype.Service;

/** Autenticación real: busca al usuario por su atributo (uid) y hace el bind con la contraseña ingresada. */
@Service
@Profile("ldap")
@RequiredArgsConstructor
public class LdapAuthServiceImpl implements LdapAuthService {

    private final LdapTemplate ldapTemplate;
    private final LdapProperties propiedades;

    @Override
    public Optional<UsuarioLdap> autenticar(String usuario, String password) {
        // where(...).is(valor) escapa el valor: no hay inyección de filtros LDAP
        LdapQuery consulta = LdapQueryBuilder.query()
                .base(propiedades.getUserSearchBase())
                .where(propiedades.getUserAttribute()).is(usuario);
        try {
            ldapTemplate.authenticate(consulta, password);

            List<String> nombres = ldapTemplate.search(consulta, (AttributesMapper<String>) atributos -> {
                Attribute cn = atributos.get("cn");
                return cn == null ? usuario : String.valueOf(cn.get());
            });
            return Optional.of(new UsuarioLdap(usuario, nombres.isEmpty() ? usuario : nombres.get(0)));
        } catch (AuthenticationException ex) {
            // Credenciales inválidas o usuario no encontrado al hacer bind
            return Optional.empty();
        } catch (CommunicationException | ServiceUnavailableException ex) {
            throw new ServicioAutenticacionNoDisponibleException(
                    "El servicio de autenticación no está disponible. Intente nuevamente más tarde", ex);
        } catch (NamingException ex) {
            throw new ServicioAutenticacionNoDisponibleException(
                    "El servicio de autenticación no está disponible. Intente nuevamente más tarde", ex);
        }
    }
}
