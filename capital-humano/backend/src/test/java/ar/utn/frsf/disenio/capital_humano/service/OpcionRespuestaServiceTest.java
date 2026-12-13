package ar.utn.frsf.disenio.capital_humano.service;

import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.mapper.OpcionRespuestaMapper;
import ar.utn.frsf.disenio.capital_humano.model.ItemOpcion;
import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import ar.utn.frsf.disenio.capital_humano.repository.OpcionRespuestaRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpcionRespuestaServiceTest {

    @Mock
    private OpcionRespuestaRepository repository;

    private OpcionRespuestaService service;

    @BeforeEach
    void setUp() {
        service = new OpcionRespuestaService(repository, new OpcionRespuestaMapper());
    }

    @Test
    void darAlta_flujoPrincipal_guardaEnMayusculasYRetornaDTO() {
        OpcionRespuestaDTO dto = new OpcionRespuestaDTO(
                null,
                "escala likert",
                "escala de 3 niveles",
                List.of(
                        new ItemOpcionDTO(null, 2, "intermedio", null),
                        new ItemOpcionDTO(null, 1, "bajo", null),
                        new ItemOpcionDTO(null, 3, "alto", null)
                )
        );

        when(repository.existsByNombreIgnoreCaseAndActivaTrue("ESCALA LIKERT")).thenReturn(false);
        when(repository.save(any(OpcionRespuesta.class))).thenAnswer(inv -> {
            OpcionRespuesta op = inv.getArgument(0);
            op.setId(10L);
            return op;
        });

        OpcionRespuestaDTO resultado = service.darAlta(dto);

        assertNotNull(resultado);
        assertEquals(10L, resultado.id());
        assertEquals("ESCALA LIKERT", resultado.nombre());
        assertEquals("ESCALA DE 3 NIVELES", resultado.descripcion());
        assertEquals(3, resultado.items().size());
        assertEquals("BAJO", resultado.items().get(0).descripcion());
        verify(repository, times(1)).save(any(OpcionRespuesta.class));
    }

    @Test
    void darAlta_flujo2A_camposFaltantes_lanzaSolicitudInvalida() {
        OpcionRespuestaDTO dto = new OpcionRespuestaDTO(null, "", "   ", List.of());

        assertThrows(SolicitudInvalidaException.class, () -> service.darAlta(dto));
        verify(repository, never()).save(any());
    }

    @Test
    void darAlta_flujo2B_nombreDuplicado_lanzaConflictoException() {
        OpcionRespuestaDTO dto = new OpcionRespuestaDTO(
                null,
                "Verdadero Falso",
                "Dos opciones",
                List.of(
                        new ItemOpcionDTO(null, 1, "VERDADERO", null),
                        new ItemOpcionDTO(null, 2, "FALSO", null)
                )
        );

        when(repository.existsByNombreIgnoreCaseAndActivaTrue("VERDADERO FALSO")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> service.darAlta(dto));
        verify(repository, never()).save(any());
    }

    @Test
    void darAlta_flujo2C_ordenNoConsecutivo_lanzaSolicitudInvalida() {
        OpcionRespuestaDTO dto = new OpcionRespuestaDTO(
                null,
                "ESCALA SALTO",
                "Orden con salto",
                List.of(
                        new ItemOpcionDTO(null, 1, "UNO", null),
                        new ItemOpcionDTO(null, 3, "TRES", null)
                )
        );

        when(repository.existsByNombreIgnoreCaseAndActivaTrue("ESCALA SALTO")).thenReturn(false);

        SolicitudInvalidaException ex = assertThrows(
                SolicitudInvalidaException.class,
                () -> service.darAlta(dto)
        );
        assertTrue(ex.getMessage().contains("consecutivo"));
    }

    @Test
    void darAlta_flujo2D_descripcionRepetida_lanzaSolicitudInvalida() {
        OpcionRespuestaDTO dto = new OpcionRespuestaDTO(
                null,
                "ESCALA REPETIDA",
                "Descripciones iguales",
                List.of(
                        new ItemOpcionDTO(null, 1, "si", null),
                        new ItemOpcionDTO(null, 2, "  SI ", null)
                )
        );

        when(repository.existsByNombreIgnoreCaseAndActivaTrue("ESCALA REPETIDA")).thenReturn(false);

        SolicitudInvalidaException ex = assertThrows(
                SolicitudInvalidaException.class,
                () -> service.darAlta(dto)
        );
        assertTrue(ex.getMessage().contains("repetida"));
    }

    // ---------------------------------------------------------------------
    // CU024 - Gestionar Opciones de Respuestas: buscar(nombre)
    // ---------------------------------------------------------------------

    @Test
    void buscar_nombreNulo_listaTodasLasActivas() {
        when(repository.listarActivasConItems()).thenReturn(List.of(
                opcion(1L, "ESCALA LIKERT", "Frecuencia"),
                opcion(2L, "SI / NO", "Dicotómica")
        ));

        List<OpcionRespuestaDTO> resultado = service.buscar(null);

        assertEquals(2, resultado.size());
        verify(repository).listarActivasConItems();
        verify(repository, never()).buscarActivasPorNombre(any());
    }

    @Test
    void buscar_nombreSoloEspacios_noEsErrorYListaTodasLasActivas() {
        when(repository.listarActivasConItems()).thenReturn(List.of(opcion(1L, "ESCALA LIKERT", "Frecuencia")));

        List<OpcionRespuestaDTO> resultado = service.buscar("   ");

        assertEquals(1, resultado.size());
        verify(repository).listarActivasConItems();
        verify(repository, never()).buscarActivasPorNombre(any());
    }

    @Test
    void buscar_conNombre_buscaPorNombreNormalizado() {
        when(repository.buscarActivasPorNombre("likert")).thenReturn(List.of(opcion(1L, "ESCALA LIKERT", "Frecuencia")));

        List<OpcionRespuestaDTO> resultado = service.buscar("  likert  ");

        assertEquals(1, resultado.size());
        assertEquals("ESCALA LIKERT", resultado.get(0).nombre());
        verify(repository).buscarActivasPorNombre("likert");
        verify(repository, never()).listarActivasConItems();
    }

    @Test
    void buscar_sinCoincidencias_retornaListaVacia() {
        when(repository.buscarActivasPorNombre("inexistente")).thenReturn(List.of());

        List<OpcionRespuestaDTO> resultado = service.buscar("inexistente");

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void buscar_retornaDTOsConDatosEItemsOrdenados() {
        OpcionRespuesta entidad = opcion(7L, "ESCALA", "Tres niveles");
        entidad.agregarItem(item(23L, 3, "ALTO"));
        entidad.agregarItem(item(21L, 1, "BAJO"));
        entidad.agregarItem(item(22L, 2, "MEDIO"));
        when(repository.listarActivasConItems()).thenReturn(List.of(entidad));

        OpcionRespuestaDTO dto = service.buscar("").get(0);

        assertEquals(7L, dto.id());
        assertEquals("ESCALA", dto.nombre());
        assertEquals("Tres niveles", dto.descripcion());
        assertEquals(List.of("BAJO", "MEDIO", "ALTO"),
                dto.items().stream().map(ItemOpcionDTO::descripcion).toList());
        assertEquals(21L, dto.items().get(0).id());
        assertNull(dto.items().get(0).ponderacion());
    }

    private static OpcionRespuesta opcion(Long id, String nombre, String descripcion) {
        OpcionRespuesta op = new OpcionRespuesta();
        op.setId(id);
        op.setNombre(nombre);
        op.setDescripcion(descripcion);
        return op;
    }

    private static ItemOpcion item(Long id, int orden, String descripcion) {
        ItemOpcion item = new ItemOpcion();
        item.setId(id);
        item.setOrden(orden);
        item.setDescripcion(descripcion);
        return item;
    }
}
