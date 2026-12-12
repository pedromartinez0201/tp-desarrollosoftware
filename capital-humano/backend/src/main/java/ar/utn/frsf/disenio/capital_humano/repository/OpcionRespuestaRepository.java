package ar.utn.frsf.disenio.capital_humano.repository;

import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio JPA para el acceso a datos y consultas personalizadas sobre la entidad {@link OpcionRespuesta}
 * (CU 024 y CU 029).
 *
 * @author Daniela Diaz
 * @version 1.0
 */
public interface OpcionRespuestaRepository extends JpaRepository<OpcionRespuesta, Long> {

    /**
     * Obtiene todas las opciones de respuesta activas junto con sus ítems asociados,
     * ordenadas alfabéticamente por nombre.
     *
     * @return lista de entidades {@link OpcionRespuesta} activas con sus ítems cargados.
     */
    @Query("SELECT DISTINCT o FROM OpcionRespuesta o LEFT JOIN FETCH o.items WHERE o.activa = true ORDER BY o.nombre ASC")
    List<OpcionRespuesta> listarActivasConItems();

    /**
     * Verifica si ya existe una opción de respuesta activa con el nombre indicado,
     * sin distinguir entre mayúsculas y minúsculas (CU 029 - Flujo Alternativo 2.B).
     *
     * @param nombre nombre de la opción de respuesta a verificar.
     * @return {@code true} si existe una opción de respuesta activa con ese nombre; {@code false} en caso contrario.
     */
    boolean existsByNombreIgnoreCaseAndActivaTrue(String nombre);

    /**
     * Busca opciones de respuesta activas cuyo nombre contenga el texto indicado (ignorando mayúsculas/minúsculas),
     * cargando sus ítems asociados y ordenándolas alfabéticamente por nombre (CU 024).
     *
     * @param nombre subcadena de texto a buscar dentro del nombre de la opción de respuesta.
     * @return lista de entidades {@link OpcionRespuesta} activas que coinciden con el criterio de búsqueda.
     */
    @Query("SELECT DISTINCT o FROM OpcionRespuesta o LEFT JOIN FETCH o.items " +
            "WHERE o.activa = true AND LOWER(o.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) " +
            "ORDER BY o.nombre ASC")
    List<OpcionRespuesta> buscarActivasPorNombre(@Param("nombre") String nombre);
}
