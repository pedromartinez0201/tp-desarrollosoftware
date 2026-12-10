package ar.utn.frsf.disenio.capital_humano.dto;

/**
 * Datos de un factor que viajan entre la API y el frontend.
 * En el alta (CU017) el id llega en null y lo asigna la base de datos.
 */
public record FactorDTO(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Long competenciaId,
        Integer nroOrden
) {
}
