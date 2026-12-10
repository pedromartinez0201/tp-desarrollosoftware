package ar.utn.frsf.disenio.capital_humano.dto;

/**
 * Datos de una competencia que viajan entre la API y el frontend.
 * En el alta (CU013) el id llega en null y lo asigna la base de datos.
 */
public record CompetenciaDTO(
        Long id,
        String codigo,
        String nombre,
        String descripcion
) {
}
