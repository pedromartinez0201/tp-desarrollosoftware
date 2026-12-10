package ar.utn.frsf.disenio.capital_humano.service;

import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.mapper.OpcionRespuestaMapper;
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
}
