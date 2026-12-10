package ar.utn.frsf.disenio.capital_humano.repository;

import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OpcionRespuestaRepository extends JpaRepository<OpcionRespuesta, Long> {

    @Query("SELECT DISTINCT o FROM OpcionRespuesta o LEFT JOIN FETCH o.items WHERE o.activa = true ORDER BY o.nombre ASC")
    List<OpcionRespuesta> listarActivasConItems();

    // CU029 (Flujo 2.B): Verifica si ya existe una opción de respuesta activa con ese nombre
    boolean existsByNombreIgnoreCaseAndActivaTrue(String nombre);

    // CU024: Busca opciones de respuesta activas cuyo nombre contenga el criterio ingresado
    @Query("SELECT DISTINCT o FROM OpcionRespuesta o LEFT JOIN FETCH o.items " +
            "WHERE o.activa = true AND LOWER(o.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) " +
            "ORDER BY o.nombre ASC")
    List<OpcionRespuesta> buscarActivasPorNombre(@Param("nombre") String nombre);
}
