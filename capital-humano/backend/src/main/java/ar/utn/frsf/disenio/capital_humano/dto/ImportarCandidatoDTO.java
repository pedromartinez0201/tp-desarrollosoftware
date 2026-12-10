package ar.utn.frsf.disenio.capital_humano.dto;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ImportarCandidatoDTO {
    private String numeroCandidato;
    private String apellido;
    private String nombre;
    private String numeroDocumento;
    private String tipoDocumento;
    private LocalDate fechaNacimiento;
    private String genero;
    private String nacionalidad;
    private String email;
    private String escolaridad;
    private boolean eliminado;
}