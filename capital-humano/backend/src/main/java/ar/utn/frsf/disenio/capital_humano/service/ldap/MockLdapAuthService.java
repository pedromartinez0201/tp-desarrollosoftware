package ar.utn.frsf.disenio.capital_humano.service.ldap;

import ar.utn.frsf.disenio.capital_humano.config.LdapProperties;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/** Reemplazo para desarrollo local: usuarios definidos en application.properties (capitalhumano.ldap.mock.usuarios). */
@Service
@Profile("!ldap")
@RequiredArgsConstructor
public class MockLdapAuthService implements LdapAuthService {

    private final LdapProperties propiedades;

    @Override
    public Optional<UsuarioLdap> autenticar(String usuario, String password) {
        return propiedades.getMock().getUsuarios().stream()
                .filter(u -> usuario.equalsIgnoreCase(u.getUsuario()) && password.equals(u.getPassword()))
                .findFirst()
                .map(u -> new UsuarioLdap(usuario, u.getNombre() == null ? usuario : u.getNombre()));
    }
}