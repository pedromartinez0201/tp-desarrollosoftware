package ar.utn.frsf.disenio.capital_humano.dto;

/** CU033 paso 2: Competencia y Factor elegidos en la ventana "Generar con IA". */
public record GenerarPreguntaIARequestDTO(
        Long competenciaId,
        Long factorId
) {
}
