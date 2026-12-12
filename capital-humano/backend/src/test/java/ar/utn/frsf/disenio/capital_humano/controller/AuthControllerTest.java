package ar.utn.frsf.disenio.capital_humano.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import ar.utn.frsf.disenio.capital_humano.dto.EstadoAuthDTO;
import ar.utn.frsf.disenio.capital_humano.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.env.MockEnvironment;

/** GET /api/auth/estado: informa si la autenticación de consultores usa el LDAP real o el mock. */
class AuthControllerTest {

    private final AuthService authService = mock(AuthService.class);

    private ResponseEntity<EstadoAuthDTO> estadoConPerfiles(String... perfiles) {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles(perfiles);
        return new AuthController(authService, environment).estado();
    }

    @Test
    @DisplayName("con el perfil ldap activo devuelve origen LDAP")
    void perfilLdap() {
        ResponseEntity<EstadoAuthDTO> respuesta = estadoConPerfiles("ldap");

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).isEqualTo(new EstadoAuthDTO("LDAP"));
        verifyNoInteractions(authService);
    }

    @Test
    @DisplayName("sin el perfil ldap devuelve origen MOCK")
    void sinPerfilLdap() {
        ResponseEntity<EstadoAuthDTO> respuesta = estadoConPerfiles();

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuesta.getBody()).isEqualTo(new EstadoAuthDTO("MOCK"));
    }

    @Test
    @DisplayName("con otros perfiles activos pero no ldap devuelve origen MOCK")
    void otrosPerfiles() {
        assertThat(estadoConPerfiles("dev", "docker").getBody()).isEqualTo(new EstadoAuthDTO("MOCK"));
    }
}
