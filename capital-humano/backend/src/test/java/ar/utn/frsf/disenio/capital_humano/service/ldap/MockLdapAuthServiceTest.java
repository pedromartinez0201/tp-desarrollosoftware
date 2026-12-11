package ar.utn.frsf.disenio.capital_humano.service.ldap;

import static org.assertj.core.api.Assertions.assertThat;

import ar.utn.frsf.disenio.capital_humano.config.LdapProperties;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Adaptador de desarrollo del puerto LdapAuthService: usuarios definidos en application.properties. */
class MockLdapAuthServiceTest {

    private MockLdapAuthService servicio;

    private static LdapProperties.UsuarioMock usuario(String uid, String password, String nombre) {
        LdapProperties.UsuarioMock u = new LdapProperties.UsuarioMock();
        u.setUsuario(uid);
        u.setPassword(password);
        u.setNombre(nombre);
        return u;
    }

    @BeforeEach
    void preparar() {
        LdapProperties propiedades = new LdapProperties();
        propiedades.getMock().setUsuarios(List.of(
                usuario("PMARTINEZ", "consultor123", "Pedro Martinez"),
                usuario("TMORLIO", "consultor456", "Tadeo Morlio"),
                usuario("SINNOMBRE", "clave", null)));
        servicio = new MockLdapAuthService(propiedades);
    }

    @Test
    @DisplayName("usuario y contraseña correctos: devuelve el usuario con su nombre completo")
    void credencialesCorrectas() {
        Optional<UsuarioLdap> resultado = servicio.autenticar("PMARTINEZ", "consultor123");

        assertThat(resultado).contains(new UsuarioLdap("PMARTINEZ", "Pedro Martinez"));
    }

    @Test
    @DisplayName("el usuario se compara sin distinguir mayúsculas")
    void usuarioSinDistinguirMayusculas() {
        assertThat(servicio.autenticar("tmorlio", "consultor456")).isPresent();
    }

    @Test
    @DisplayName("la contraseña sí distingue mayúsculas")
    void passwordDistingueMayusculas() {
        assertThat(servicio.autenticar("PMARTINEZ", "CONSULTOR123")).isEmpty();
    }

    @Test
    @DisplayName("contraseña incorrecta: Optional vacío")
    void passwordIncorrecta() {
        assertThat(servicio.autenticar("PMARTINEZ", "otra")).isEmpty();
    }

    @Test
    @DisplayName("usuario inexistente: Optional vacío")
    void usuarioInexistente() {
        assertThat(servicio.autenticar("NOEXISTE", "consultor123")).isEmpty();
    }

    @Test
    @DisplayName("la contraseña de un usuario no sirve para otro")
    void passwordDeOtroUsuario() {
        assertThat(servicio.autenticar("PMARTINEZ", "consultor456")).isEmpty();
    }

    @Test
    @DisplayName("usuario sin nombre configurado: usa el identificador como nombre")
    void sinNombreUsaElIdentificador() {
        Optional<UsuarioLdap> resultado = servicio.autenticar("SINNOMBRE", "clave");

        assertThat(resultado).contains(new UsuarioLdap("SINNOMBRE", "SINNOMBRE"));
    }

    @Test
    @DisplayName("sin usuarios configurados: nadie puede autenticarse")
    void sinUsuariosConfigurados() {
        MockLdapAuthService vacio = new MockLdapAuthService(new LdapProperties());

        assertThat(vacio.autenticar("PMARTINEZ", "consultor123")).isEmpty();
    }
}