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
        String competenciaNombre,
        Integer nroOrden
) {
    /** Constructor de conveniencia para solicitudes de alta/edición sin nombre de competencia. */
    public FactorDTO(
            Long id,
            String codigo,
            String nombre,
            String descripcion,
            Long competenciaId,
            Integer nroOrden
    ) {
        this(id, codigo, nombre, descripcion, competenciaId, null, nroOrden);
    }
}