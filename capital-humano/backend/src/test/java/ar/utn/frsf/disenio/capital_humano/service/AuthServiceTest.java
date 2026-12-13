package ar.utn.frsf.disenio.capital_humano.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ar.utn.frsf.disenio.capital_humano.dto.AuthResponseDTO;
import ar.utn.frsf.disenio.capital_humano.exception.CredencialesInvalidasException;
import ar.utn.frsf.disenio.capital_humano.exception.ServicioAutenticacionNoDisponibleException;
import ar.utn.frsf.disenio.capital_humano.model.Candidato;
import ar.utn.frsf.disenio.capital_humano.model.Cuestionario;
import ar.utn.frsf.disenio.capital_humano.model.EstadoCuestionario;
import ar.utn.frsf.disenio.capital_humano.model.Perfil;
import ar.utn.frsf.disenio.capital_humano.repository.CandidatoRepository;
import ar.utn.frsf.disenio.capital_humano.repository.CuestionarioRepository;
import ar.utn.frsf.disenio.capital_humano.service.ldap.LdapAuthService;
import ar.utn.frsf.disenio.capital_humano.service.ldap.UsuarioLdap;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** CU001 - Autenticar usuario. Solo Mockito: no levanta Spring, base de datos ni LDAP. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private LdapAuthService ldapAuthService;
    @Mock
    private CandidatoRepository candidatoRepository;
    @Mock
    private CuestionarioRepository cuestionarioRepository;

    @InjectMocks
    private AuthService authService;

    // ------------------------------------------------------------------ Consultor (flujo principal)

    @Nested
    @DisplayName("autenticarConsultor")
    class AutenticarConsultor {

        @Test
        @DisplayName("credenciales correctas: devuelve el perfil CONSULTOR con sus permisos")
        void credencialesCorrectas() {
            when(ldapAuthService.autenticar("PMARTINEZ", "consultor123"))
                    .thenReturn(Optional.of(new UsuarioLdap("PMARTINEZ", "Pedro Martinez")));

            AuthResponseDTO respuesta = authService.autenticarConsultor("PMARTINEZ", "consultor123");

            assertThat(respuesta.isAutenticado()).isTrue();
            assertThat(respuesta.getPerfil()).isEqualTo("CONSULTOR");
            assertThat(respuesta.getUsuario()).isEqualTo("PMARTINEZ");
            assertThat(respuesta.getNombre()).isEqualTo("Pedro Martinez");
            assertThat(respuesta.getPermisos()).containsExactlyElementsOf(Perfil.CONSULTOR.getPermisos());
            assertThat(respuesta.getCandidatoId()).isNull();
            assertThat(respuesta.getCuestionarioId()).isNull();
        }

        @Test
        @DisplayName("el identificador se normaliza a mayúsculas y sin espacios antes de consultar al LDAP")
        void normalizaElUsuario() {
            when(ldapAuthService.autenticar("PMARTINEZ", "consultor123"))
                    .thenReturn(Optional.of(new UsuarioLdap("PMARTINEZ", "Pedro Martinez")));

            authService.autenticarConsultor("  pmartinez  ", "consultor123");

            verify(ldapAuthService).autenticar("PMARTINEZ", "consultor123");
        }

        @Test
        @DisplayName("la contraseña se envía tal cual: no se normaliza ni cambia de mayúsculas")
        void laPasswordNoSeModifica() {
            when(ldapAuthService.autenticar("TMORLIO", " Clave Con Espacios "))
                    .thenReturn(Optional.of(new UsuarioLdap("TMORLIO", "Tadeo Morlio")));

            authService.autenticarConsultor("tmorlio", " Clave Con Espacios ");

            verify(ldapAuthService).autenticar("TMORLIO", " Clave Con Espacios ");
        }

        @Test
        @DisplayName("5.A: el LDAP no reconoce al usuario o la contraseña -> mensaje exacto del CU")
        void ldapRechazaLasCredenciales() {
            when(ldapAuthService.autenticar("PMARTINEZ", "incorrecta")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.autenticarConsultor("PMARTINEZ", "incorrecta"))
                    .isInstanceOf(CredencialesInvalidasException.class)
                    .hasMessage("El usuario o la contraseña no son válidos")
                    .hasMessage(AuthService.MSG_CONSULTOR_INVALIDO);
        }

        @Test
        @DisplayName("si el LDAP no responde la excepción se propaga (no es lo mismo que credenciales inválidas)")
        void ldapNoDisponible() {
            when(ldapAuthService.autenticar(anyString(), anyString()))
                    .thenThrow(new ServicioAutenticacionNoDisponibleException("LDAP caído", new RuntimeException()));

            assertThatThrownBy(() -> authService.autenticarConsultor("PMARTINEZ", "consultor123"))
                    .isInstanceOf(ServicioAutenticacionNoDisponibleException.class);
        }

        @ParameterizedTest(name = "usuario inválido \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "PEDRO MARTINEZ", "PMAR$INEZ", "ABCDEFGHIJKLMNOP" /* 16 caracteres */})
        @DisplayName("usuario vacío, con formato inválido o de más de 15 caracteres: rechaza sin consultar al LDAP")
        void usuarioInvalido(String usuario) {
            assertThatThrownBy(() -> authService.autenticarConsultor(usuario, "consultor123"))
                    .isInstanceOf(CredencialesInvalidasException.class)
                    .hasMessage(AuthService.MSG_CONSULTOR_INVALIDO);

            verifyNoInteractions(ldapAuthService);
        }

        @ParameterizedTest(name = "password inválida \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "123456789012345678901" /* 21 caracteres */})
        @DisplayName("password vacía o de más de 20 caracteres: rechaza sin consultar al LDAP (evita bind anónimo)")
        void passwordInvalida(String password) {
            assertThatThrownBy(() -> authService.autenticarConsultor("PMARTINEZ", password))
                    .isInstanceOf(CredencialesInvalidasException.class)
                    .hasMessage(AuthService.MSG_CONSULTOR_INVALIDO);

            verifyNoInteractions(ldapAuthService);
        }

        @Test
        @DisplayName("límites exactos (usuario de 15 y password de 20 caracteres) son válidos")
        void limitesExactos() {
            String usuario = "ABCDEFGHIJKLMNO"; // 15
            String password = "12345678901234567890"; // 20
            when(ldapAuthService.autenticar(usuario, password))
                    .thenReturn(Optional.of(new UsuarioLdap(usuario, "Usuario Limite")));

            AuthResponseDTO respuesta = authService.autenticarConsultor(usuario, password);

            assertThat(respuesta.isAutenticado()).isTrue();
            assertThat(AuthService.MAX_USUARIO).isEqualTo(15);
            assertThat(AuthService.MAX_PASSWORD).isEqualTo(20);
        }

        @Test
        @DisplayName("acepta los caracteres especiales permitidos en el UID (. _ @ -)")
        void formatoConCaracteresPermitidos() {
            when(ldapAuthService.autenticar("P.MARTI_1@X-Y", "consultor123"))
                    .thenReturn(Optional.of(new UsuarioLdap("P.MARTI_1@X-Y", "Pedro")));

            assertThat(authService.autenticarConsultor("p.marti_1@x-y", "consultor123").isAutenticado())
                    .isTrue();
        }
    }

    // ------------------------------------------------------------------ Candidato (flujo alternativo 3.A)

    @Nested
    @DisplayName("validarAccesoCuestionario")
    class ValidarAccesoCuestionario {

        private Candidato candidatoConId(long id) {
            Candidato candidato = mock(Candidato.class);
            when(candidato.getId()).thenReturn(id);
            return candidato;
        }

        @ParameterizedTest(name = "estado {0}")
        @EnumSource(value = EstadoCuestionario.class, names = {"ACTIVO", "EN_PROCESO"})
        @DisplayName("documento y clave correctos con cuestionario habilitado: devuelve el perfil CANDIDATO")
        void accesoCorrecto(EstadoCuestionario estado) {
            Candidato candidato = candidatoConId(7L);
            when(candidato.getNumeroCandidato()).thenReturn("018");
            when(candidato.getApellido()).thenReturn("Perez");
            when(candidato.getNombre()).thenReturn("Juan");
            Cuestionario cuestionario = mock(Cuestionario.class);
            when(cuestionario.getEstado()).thenReturn(estado);
            when(cuestionario.getId()).thenReturn(99L);
            when(candidatoRepository.buscarPorDocumento("DNI", "35123456")).thenReturn(Optional.of(candidato));
            when(cuestionarioRepository.findByClaveIngresoAndCandidatoId("ABCD1234", 7L))
                    .thenReturn(Optional.of(cuestionario));

            AuthResponseDTO respuesta = authService.validarAccesoCuestionario("DNI", "35123456", "ABCD1234");

            assertThat(respuesta.isAutenticado()).isTrue();
            assertThat(respuesta.getPerfil()).isEqualTo("CANDIDATO");
            assertThat(respuesta.getUsuario()).isEqualTo("018");
            assertThat(respuesta.getNombre()).isEqualTo("Perez Juan");
            assertThat(respuesta.getPermisos()).containsExactlyElementsOf(Perfil.CANDIDATO.getPermisos());
            assertThat(respuesta.getCandidatoId()).isEqualTo(7L);
            assertThat(respuesta.getCuestionarioId()).isEqualTo(99L);
        }

        @Test
        @DisplayName("tipo, número y clave se normalizan (trim y mayúsculas) antes de buscar")
        void normalizaLosDatos() {
            Candidato candidato = candidatoConId(7L);
            when(candidato.getNumeroCandidato()).thenReturn("018");
            when(candidato.getApellido()).thenReturn("Perez");
            when(candidato.getNombre()).thenReturn("Juan");
            Cuestionario cuestionario = mock(Cuestionario.class);
            when(cuestionario.getEstado()).thenReturn(EstadoCuestionario.ACTIVO);
            when(cuestionario.getId()).thenReturn(1L);
            when(candidatoRepository.buscarPorDocumento("DNI", "35123456A")).thenReturn(Optional.of(candidato));
            when(cuestionarioRepository.findByClaveIngresoAndCandidatoId("ABCD1234", 7L))
                    .thenReturn(Optional.of(cuestionario));

            authService.validarAccesoCuestionario("  dni ", " 35123456a ", " abcd1234 ");

            verify(candidatoRepository).buscarPorDocumento("DNI", "35123456A");
            verify(cuestionarioRepository).findByClaveIngresoAndCandidatoId("ABCD1234", 7L);
        }

        @Test
        @DisplayName("un ingreso válido se registra como acceso al cuestionario (CU026: cantidad máxima de accesos)")
        void registraElAcceso() {
            Candidato candidato = candidatoConId(7L);
            when(candidato.getNumeroCandidato()).thenReturn("018");
            when(candidato.getApellido()).thenReturn("Perez");
            when(candidato.getNombre()).thenReturn("Juan");
            Cuestionario cuestionario = mock(Cuestionario.class);
            when(cuestionario.getEstado()).thenReturn(EstadoCuestionario.EN_PROCESO);
            when(cuestionario.getId()).thenReturn(99L);
            when(candidatoRepository.buscarPorDocumento("DNI", "35123456")).thenReturn(Optional.of(candidato));
            when(cuestionarioRepository.findByClaveIngresoAndCandidatoId("ABCD1234", 7L))
                    .thenReturn(Optional.of(cuestionario));

            authService.validarAccesoCuestionario("DNI", "35123456", "ABCD1234");

            verify(cuestionario).registrarAcceso(any(LocalDateTime.class));
        }

        @Test
        @DisplayName("3.A.2: el candidato no existe -> mensaje exacto del CU y no se consulta el cuestionario")
        void candidatoInexistente() {
            when(candidatoRepository.buscarPorDocumento("DNI", "99999999")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.validarAccesoCuestionario("DNI", "99999999", "ABCD1234"))
                    .isInstanceOf(CredencialesInvalidasException.class)
                    .hasMessage("Los datos ingresados no son válidos o no existe un cuestionario para el Candidato")
                    .hasMessage(AuthService.MSG_CUESTIONARIO_INVALIDO);

            verifyNoInteractions(cuestionarioRepository);
        }

        @Test
        @DisplayName("la clave no corresponde a un cuestionario del candidato -> mismo mensaje")
        void claveIncorrecta() {
            Candidato candidato = candidatoConId(7L);
            when(candidatoRepository.buscarPorDocumento("DNI", "35123456")).thenReturn(Optional.of(candidato));
            when(cuestionarioRepository.findByClaveIngresoAndCandidatoId("ZZZZ9999", 7L))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.validarAccesoCuestionario("DNI", "35123456", "ZZZZ9999"))
                    .isInstanceOf(CredencialesInvalidasException.class)
                    .hasMessage(AuthService.MSG_CUESTIONARIO_INVALIDO);
        }

        @ParameterizedTest(name = "estado {0}")
        @EnumSource(value = EstadoCuestionario.class, names = {"ACTIVO", "EN_PROCESO"}, mode = EnumSource.Mode.EXCLUDE)
        @DisplayName("cuestionario en un estado no habilitado (completo, incompleto, sin contestar): no permite ingresar")
        void estadoNoHabilitado(EstadoCuestionario estado) {
            Candidato candidato = candidatoConId(7L);
            Cuestionario cuestionario = mock(Cuestionario.class);
            when(cuestionario.getEstado()).thenReturn(estado);
            when(candidatoRepository.buscarPorDocumento("DNI", "35123456")).thenReturn(Optional.of(candidato));
            when(cuestionarioRepository.findByClaveIngresoAndCandidatoId("ABCD1234", 7L))
                    .thenReturn(Optional.of(cuestionario));

            assertThatThrownBy(() -> authService.validarAccesoCuestionario("DNI", "35123456", "ABCD1234"))
                    .isInstanceOf(CredencialesInvalidasException.class)
                    .hasMessage(AuthService.MSG_CUESTIONARIO_INVALIDO);

            // Un ingreso rechazado no cuenta como acceso
            verify(cuestionario, never()).registrarAcceso(any());
        }

        @Test
        @DisplayName("tipo de documento vacío: rechaza sin consultar los repositorios")
        void tipoVacio() {
            assertThatThrownBy(() -> authService.validarAccesoCuestionario("", "35123456", "ABCD1234"))
                    .isInstanceOf(CredencialesInvalidasException.class)
                    .hasMessage(AuthService.MSG_CUESTIONARIO_INVALIDO);

            verifyNoInteractions(candidatoRepository, cuestionarioRepository);
        }

        @Test
        @DisplayName("número de documento nulo: rechaza sin consultar los repositorios")
        void numeroNulo() {
            assertThatThrownBy(() -> authService.validarAccesoCuestionario("DNI", null, "ABCD1234"))
                    .isInstanceOf(CredencialesInvalidasException.class);

            verifyNoInteractions(candidatoRepository, cuestionarioRepository);
        }

        @Test
        @DisplayName("clave en blanco: rechaza sin consultar los repositorios")
        void claveEnBlanco() {
            assertThatThrownBy(() -> authService.validarAccesoCuestionario("DNI", "35123456", "   "))
                    .isInstanceOf(CredencialesInvalidasException.class);

            verifyNoInteractions(candidatoRepository, cuestionarioRepository);
            verify(ldapAuthService, never()).autenticar(anyString(), anyString());
        }
    }
}