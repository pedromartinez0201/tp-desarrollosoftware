package ar.utn.frsf.disenio.capital_humano.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Respuesta de una autenticación exitosa. Los errores salen como ProblemDetail (401 / 503). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponseDTO {
    private boolean autenticado;
    /** CONSULTOR o CANDIDATO. */
    private String perfil;
    /** Consultor: identificador en mayúsculas. Candidato: número de candidato. */
    private String usuario;
    private String nombre;
    private List<String> permisos;
    /** Solo para CANDIDATO (CU026). */
    private Long candidatoId;
    private Long cuestionarioId;
}