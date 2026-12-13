package ar.utn.frsf.disenio.capital_humano.ia;

import static org.assertj.core.api.Assertions.assertThat;

import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class GeneradorPreguntaSimuladoTest {

    @Test
    void eligeLaOpcionConMasItemsYReparteDiezPuntos() {
        OpcionRespuestaDTO siNo = opcion(1L, 2);
        OpcionRespuestaDTO likert = opcion(2L, 5);

        PreguntaSugeridaIA sugerida = new GeneradorPreguntaSimulado().generar(new SolicitudPreguntaIA(
                "Lealtad", null, "Credibilidad", null, List.of(siNo, likert), List.of()));

        assertThat(sugerida.opcionRespuestaId()).isEqualTo(2L);
        assertThat(sugerida.ponderaciones()).extracting(PreguntaSugeridaIA.Ponderacion::ponderacion)
                .containsExactly(0.0, 1.0, 2.0, 3.0, 4.0);
        assertThat(sugerida.enunciado()).contains("credibilidad");
    }

    @Test
    void lasPonderacionesSumanDiezAunqueNoDividanExacto() {
        for (int n = 1; n <= 9; n++) {
            double suma = GeneradorPreguntaSimulado.ponderacionesCrecientes(opcion(1L, n).items()).stream()
                    .mapToDouble(PreguntaSugeridaIA.Ponderacion::ponderacion)
                    .sum();
            assertThat(suma).as("con %d ítems", n).isCloseTo(10.0, org.assertj.core.data.Offset.offset(1e-9));
        }
    }

    private static OpcionRespuestaDTO opcion(Long id, int cantidadItems) {
        List<ItemOpcionDTO> items = IntStream.rangeClosed(1, cantidadItems)
                .mapToObj(i -> new ItemOpcionDTO(id * 100 + i, i, "ITEM " + i, null))
                .toList();
        return new OpcionRespuestaDTO(id, "Opcion " + id, null, items);
    }
}
