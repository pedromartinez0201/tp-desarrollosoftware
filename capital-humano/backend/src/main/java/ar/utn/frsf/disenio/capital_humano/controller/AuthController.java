package ar.utn.frsf.disenio.capital_humano.controller;

import ar.utn.frsf.disenio.capital_humano.dto.AccesoCuestionarioRequestDTO;
import ar.utn.frsf.disenio.capital_humano.dto.AuthResponseDTO;
import ar.utn.frsf.disenio.capital_humano.dto.EstadoAuthDTO;
import ar.utn.frsf.disenio.capital_humano.dto.LoginConsultorRequestDTO;
import ar.utn.frsf.disenio.capital_humano.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final Environment environment;

    /** Origen de la autenticación de consultores: LDAP si el perfil "ldap" está activo, si no MOCK. */
    @GetMapping("/estado")
    public ResponseEntity<EstadoAuthDTO> estado() {
        boolean ldap = environment.acceptsProfiles(Profiles.of("ldap"));
        return ResponseEntity.ok(new EstadoAuthDTO(ldap ? "LDAP" : "MOCK"));
    }

    /** 200 con perfil y permisos; 401 "El usuario o la contraseña no son válidos"; 503 si el LDAP no responde. */
    @PostMapping("/login-consultor")
    public ResponseEntity<AuthResponseDTO> loginConsultor(@RequestBody LoginConsultorRequestDTO request) {
        return ResponseEntity.ok(authService.autenticarConsultor(request.getUsuario(), request.getPassword()));
    }

    /** 200 con el cuestionario habilitado (CU026); 401 "Los datos ingresados no son válidos o no existe un cuestionario para el Candidato". */
    @PostMapping("/acceso-cuestionario")
    public ResponseEntity<AuthResponseDTO> accesoCuestionario(@RequestBody AccesoCuestionarioRequestDTO request) {
        return ResponseEntity.ok(authService.validarAccesoCuestionario(
                request.getTipoDocumento(), request.getNumeroDocumento(), request.getClave()));
    }
}