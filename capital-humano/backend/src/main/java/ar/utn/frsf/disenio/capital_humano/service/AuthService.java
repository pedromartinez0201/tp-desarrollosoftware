package ar.utn.frsf.disenio.capital_humano.service;

import ar.utn.frsf.disenio.capital_humano.dto.AuthResponseDTO;
import ar.utn.frsf.disenio.capital_humano.exception.CredencialesInvalidasException;
import ar.utn.frsf.disenio.capital_humano.model.Candidato;
import ar.utn.frsf.disenio.capital_humano.model.Cuestionario;
import ar.utn.frsf.disenio.capital_humano.model.EstadoCuestionario;
import ar.utn.frsf.disenio.capital_humano.model.Perfil;
import ar.utn.frsf.disenio.capital_humano.repository.CandidatoRepository;
import ar.utn.frsf.disenio.capital_humano.repository.CuestionarioRepository;
import ar.utn.frsf.disenio.capital_humano.service.ldap.LdapAuthService;
import ar.utn.frsf.disenio.capital_humano.service.ldap.UsuarioLdap;
import ar.utn.frsf.disenio.capital_humano.util.TextoUtil;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CU001 - Autenticar usuario. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    /** Límites que define el LDAP de la organización (requerimientos especiales del CU001). */
    public static final int MAX_USUARIO = 15;
    public static final int MAX_PASSWORD = 20;

    public static final String MSG_CONSULTOR_INVALIDO = "El usuario o la contraseña no son válidos";
    public static final String MSG_CUESTIONARIO_INVALIDO =
            "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato";

    private static final Pattern FORMATO_USUARIO = Pattern.compile("^[A-Z0-9._@-]+$");

    /** 3.A.2: el candidato solo puede ingresar con un cuestionario activo o en proceso. */
    private static final Set<EstadoCuestionario> ESTADOS_HABILITADOS =
            EnumSet.of(EstadoCuestionario.ACTIVO, EstadoCuestionario.EN_PROCESO);

    private final LdapAuthService ldapAuthService;
    private final CandidatoRepository candidatoRepository;
    private final CuestionarioRepository cuestionarioRepository;

    /** Flujo principal (pasos 4 a 6): el identificador se normaliza SIEMPRE a mayúsculas. */
    public AuthResponseDTO autenticarConsultor(String usuario, String password) {
        String identificador = TextoUtil.normalizar(usuario).toUpperCase(Locale.ROOT);
        validarLongitudYFormato(identificador, password);

        UsuarioLdap autenticado = ldapAuthService.autenticar(identificador, password)
                .orElseThrow(() -> new CredencialesInvalidasException(MSG_CONSULTOR_INVALIDO));

        Perfil perfil = Perfil.CONSULTOR;
        return AuthResponseDTO.builder()
                .autenticado(true)
                .perfil(perfil.name())
                .usuario(autenticado.usuario())
                .nombre(autenticado.nombreCompleto())
                .permisos(perfil.getPermisos())
                .build();
    }

    /**
     * Flujo alternativo 3.A (pasos 3.A.1 a 3.A.4). Todos los fallos devuelven el mismo mensaje: no revela cuál dato falló.
     * Un ingreso válido se registra como acceso al cuestionario (escritura: no es readOnly).
     */
    @Transactional
    public AuthResponseDTO validarAccesoCuestionario(String tipoDocumento, String numeroDocumento, String clave) {
        String tipo = TextoUtil.normalizar(tipoDocumento).toUpperCase(Locale.ROOT);
        String numero = TextoUtil.normalizar(numeroDocumento).toUpperCase(Locale.ROOT);
        String claveIngreso = TextoUtil.normalizar(clave).toUpperCase(Locale.ROOT);
        if (tipo.isEmpty() || numero.isEmpty() || claveIngreso.isEmpty()) {
            throw new CredencialesInvalidasException(MSG_CUESTIONARIO_INVALIDO);
        }

        Candidato candidato = candidatoRepository.buscarPorDocumento(tipo, numero)
                .orElseThrow(() -> new CredencialesInvalidasException(MSG_CUESTIONARIO_INVALIDO));

        Cuestionario cuestionario = cuestionarioRepository
                .findByClaveIngresoAndCandidatoId(claveIngreso, candidato.getId())
                .filter(c -> ESTADOS_HABILITADOS.contains(c.getEstado()))
                .orElseThrow(() -> new CredencialesInvalidasException(MSG_CUESTIONARIO_INVALIDO));

        cuestionario.registrarAcceso(LocalDateTime.now());

        Perfil perfil = Perfil.CANDIDATO;
        return AuthResponseDTO.builder()
                .autenticado(true)
                .perfil(perfil.name())
                .usuario(candidato.getNumeroCandidato())
                .nombre(candidato.getApellido() + " " + candidato.getNombre())
                .permisos(perfil.getPermisos())
                .candidatoId(candidato.getId())
                .cuestionarioId(cuestionario.getId())
                .build();
    }

    /**
     * Un usuario o contraseña fuera de los límites del LDAP no puede ser válido: se responde con el mismo
     * mensaje del 5.A. Además evita enviar un bind con contraseña vacía (algunos servidores lo aceptan como anónimo).
     */
    private void validarLongitudYFormato(String identificador, String password) {
        boolean invalido = identificador.isEmpty()
                || identificador.length() > MAX_USUARIO
                || !FORMATO_USUARIO.matcher(identificador).matches()
                || password == null
                || password.isBlank()
                || password.length() > MAX_PASSWORD;
        if (invalido) {
            throw new CredencialesInvalidasException(MSG_CONSULTOR_INVALIDO);
        }
    }
}