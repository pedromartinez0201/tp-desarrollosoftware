package ar.utn.frsf.disenio.capital_humano.mapper;

import ar.utn.frsf.disenio.capital_humano.dto.CandidatoDTO;
import ar.utn.frsf.disenio.capital_humano.dto.ImportarCandidatoDTO;
import ar.utn.frsf.disenio.capital_humano.model.Candidato;
import ar.utn.frsf.disenio.capital_humano.model.Cuestionario;
import java.time.LocalDate;
import java.util.Locale;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class CandidatoMapper {

    private static final Set<String> TIPOS_DOC_VALIDOS = Set.of("DNI", "LE", "LC", "PP");
    private static final Set<String> GENEROS_VALIDOS = Set.of("H", "M");

    public CandidatoDTO mapToDTO(Candidato candidato) {
        return CandidatoDTO.builder()
                .id(candidato.getId())
                .apellido(candidato.getApellido())
                .nombre(candidato.getNombre())
                .tipoDocumento(candidato.getTipoDocumento())
                .numeroDocumento(candidato.getNumeroDocumento())
                .numeroCandidato(candidato.getNumeroCandidato())
                .build();
    }

    public List<CandidatoDTO> mapToDTO(List<Candidato> candidatos) {
        return candidatos.stream().map(c -> mapToDTO(c)).toList();
    }

    /** Agrega el estado del cuestionario que impide evaluar de nuevo al candidato (null si no hay ninguno). */
    public CandidatoDTO mapToDTO(Candidato candidato, List<Cuestionario> cuestionarios) {
        CandidatoDTO dto = mapToDTO(candidato);
        dto.setEstadoCuestionario(cuestionarios.stream()
                .filter(cuestionario -> !cuestionario.permiteNuevaEvaluacion())
                .map(cuestionario -> cuestionario.getEstado().name())
                .findFirst()
                .orElse(null));
        return dto;
    }

    /** Parsea y valida una fila de 11 columnas separadas por ';' del CSV de CU006. */
    public ImportarCandidatoDTO toImportarCandidatoDTO(String[] cols, int nroFila) {
        String numeroCandidato = cols[0].trim();
        if (numeroCandidato.isEmpty() || !numeroCandidato.matches("\\d+")) {
            throw new IllegalArgumentException("Fila " + nroFila + ": 'Nro candidato' debe ser numérico.");
        }

        String apellido = capitalizar(cols[1]);
        String nombre = capitalizar(cols[2]);
        String numeroDocumento = cols[3].trim().toUpperCase();
        String tipoDocumento = cols[4].trim().toUpperCase();
        String fechaRaw = cols[5].trim();
        String genero = cols[6].trim().toUpperCase();
        String nacionalidad = cols[7].trim().toUpperCase();
        String email = cols[8].trim();
        String escolaridad = cols[9].trim().toUpperCase();
        String eliminadoRaw = cols[10].trim();

        if (apellido.isEmpty() || nombre.isEmpty() || numeroDocumento.isEmpty() || email.isEmpty()) {
            throw new IllegalArgumentException("Fila " + nroFila + ": posee campos obligatorios vacíos.");
        }
        if (!TIPOS_DOC_VALIDOS.contains(tipoDocumento)) {
            throw new IllegalArgumentException(
                    "Fila " + nroFila + ": tipo de documento inválido (" + tipoDocumento + ").");
        }

        LocalDate fechaNacimiento;
        try {
            fechaNacimiento = LocalDate.parse(fechaRaw);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Fila " + nroFila + ": 'Fecha de nacimiento' debe tener formato aaaa-mm-dd.");
        }

        if (!GENEROS_VALIDOS.contains(genero)) {
            throw new IllegalArgumentException(
                    "Fila " + nroFila + ": género inválido (" + genero + "), debe ser H o M.");
        }
        if (!eliminadoRaw.equalsIgnoreCase("true") && !eliminadoRaw.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException(
                    "Fila " + nroFila + ": valor de Eliminado inválido (" + eliminadoRaw + ").");
        }

        return ImportarCandidatoDTO.builder()
                .numeroCandidato(numeroCandidato)
                .apellido(apellido)
                .nombre(nombre)
                .numeroDocumento(numeroDocumento)
                .tipoDocumento(tipoDocumento)
                .fechaNacimiento(fechaNacimiento)
                .genero(genero)
                .nacionalidad(nacionalidad)
                .email(email)
                .escolaridad(escolaridad)
                .eliminado(Boolean.parseBoolean(eliminadoRaw))
                .build();
    }

    public Candidato toEntity(ImportarCandidatoDTO dto) {
        return Candidato.builder()
                .numeroCandidato(dto.getNumeroCandidato())
                .apellido(dto.getApellido())
                .nombre(dto.getNombre())
                .tipoDocumento(dto.getTipoDocumento())
                .numeroDocumento(dto.getNumeroDocumento())
                .eliminado(false)
                .build();
    }

    public void actualizarEntidad(Candidato candidato, ImportarCandidatoDTO dto) {
        candidato.setApellido(dto.getApellido());
        candidato.setNombre(dto.getNombre());
        candidato.setTipoDocumento(dto.getTipoDocumento());
        candidato.setNumeroDocumento(dto.getNumeroDocumento());
        candidato.setEliminado(false);
    }

    private String capitalizar(String valor) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            return "";
        }
        String[] palabras = limpio.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < palabras.length; i++) {
            if (i > 0) sb.append(' ');
            String palabra = palabras[i].toLowerCase(Locale.ROOT);
            sb.append(Character.toUpperCase(palabra.charAt(0)))
              .append(palabra.substring(1));
        }
        return sb.toString();
    }
}