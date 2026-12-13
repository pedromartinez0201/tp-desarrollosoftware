package ar.utn.frsf.disenio.capital_humano.repository;

import static org.assertj.core.api.Assertions.assertThat;

import ar.utn.frsf.disenio.capital_humano.model.ItemOpcion;
import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consultas del CU024 contra H2. Usa nombres con el prefijo "QZX" para no depender
 * de las opciones que ya carga data.sql.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OpcionRespuestaRepositoryTest {

    @Autowired
    private OpcionRespuestaRepository repository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        guardar("QZX ESCALA FRECUENCIA", true);
        guardar("QZX ACUERDO", true);
        guardar("QZX ESCALA DADA DE BAJA", false);
        // Las consultas tienen que leer de la base, no de la caché de Hibernate
        entityManager.clear();
    }

    @Test
    void buscarActivasPorNombre_criterioContiene_sinDistinguirMayusculas() {
        List<OpcionRespuesta> resultado = repository.buscarActivasPorNombre("qzx escala");

        assertThat(resultado).extracting(OpcionRespuesta::getNombre)
                .containsExactly("QZX ESCALA FRECUENCIA");
    }

    @Test
    void buscarActivasPorNombre_excluyeInactivasYOrdenaPorNombre() {
        List<OpcionRespuesta> resultado = repository.buscarActivasPorNombre("QZX");

        assertThat(resultado).extracting(OpcionRespuesta::getNombre)
                .containsExactly("QZX ACUERDO", "QZX ESCALA FRECUENCIA");
    }

    @Test
    void buscarActivasPorNombre_traeLosItemsSinDuplicarLaOpcion() {
        List<OpcionRespuesta> resultado = repository.buscarActivasPorNombre("QZX ACUERDO");

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getItems()).extracting(ItemOpcion::getOrden)
                .containsExactly(1, 2);
    }

    @Test
    void listarActivasConItems_noIncluyeInactivas() {
        List<OpcionRespuesta> resultado = repository.listarActivasConItems();

        assertThat(resultado).extracting(OpcionRespuesta::getNombre)
                .contains("QZX ACUERDO", "QZX ESCALA FRECUENCIA")
                .doesNotContain("QZX ESCALA DADA DE BAJA");
    }

    private void guardar(String nombre, boolean activa) {
        OpcionRespuesta opcion = new OpcionRespuesta();
        opcion.setNombre(nombre);
        opcion.setDescripcion("Descripción de " + nombre);
        opcion.setActiva(activa);
        opcion.agregarItem(item(1, "SI"));
        opcion.agregarItem(item(2, "NO"));
        repository.saveAndFlush(opcion);
    }

    private static ItemOpcion item(int orden, String descripcion) {
        ItemOpcion item = new ItemOpcion();
        item.setOrden(orden);
        item.setDescripcion(descripcion);
        return item;
    }
}
