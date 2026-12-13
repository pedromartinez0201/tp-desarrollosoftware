package ar.utn.frsf.disenio.capital_humano.ia;

import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Generador sin IA: se usa cuando no hay API key configurada y en los tests. Elige la opción de
 * respuesta con más ítems y reparte los 10 puntos en forma creciente según el orden de los ítems.
 */
public class GeneradorPreguntaSimulado implements GeneradorPreguntaIA {

    @Override
    public PreguntaSugeridaIA generar(SolicitudPreguntaIA solicitud) {
        OpcionRespuestaDTO opcion = solicitud.opcionesRespuesta().stream()
                .max(Comparator.comparingInt(o -> o.items().size()))
                .orElse(null);

        return new PreguntaSugeridaIA(
                "PREGUNTA SIMULADA - " + solicitud.factor(),
                "¿Con qué frecuencia demuestra " + solicitud.factor().toLowerCase()
                        + " en su trabajo diario?",
                "Pregunta generada sin IA (no hay API key configurada). Evalúa el factor "
                        + solicitud.factor() + " de la competencia " + solicitud.competencia() + ".",
                opcion == null ? null : opcion.id(),
                opcion == null ? List.of() : ponderacionesCrecientes(opcion.items()));
    }

    /** Pesos 0, 1, 2, ... proporcionales y redondeados a 2 decimales; el último ajusta para sumar 10. */
    static List<PreguntaSugeridaIA.Ponderacion> ponderacionesCrecientes(List<ItemOpcionDTO> items) {
        List<ItemOpcionDTO> ordenados = items.stream()
                .sorted(Comparator.comparing(ItemOpcionDTO::orden))
                .toList();
        int n = ordenados.size();
        if (n == 0) {
            return List.of();
        }
        if (n == 1) {
            return List.of(new PreguntaSugeridaIA.Ponderacion(ordenados.getFirst().id(), 10.0));
        }

        BigDecimal total = BigDecimal.valueOf((long) n * (n - 1) / 2);
        BigDecimal acumulado = BigDecimal.ZERO;
        List<PreguntaSugeridaIA.Ponderacion> resultado = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            BigDecimal valor = i == n - 1
                    ? BigDecimal.TEN.subtract(acumulado)
                    : BigDecimal.TEN.multiply(BigDecimal.valueOf(i)).divide(total, 2, RoundingMode.HALF_UP);
            acumulado = acumulado.add(valor);
            resultado.add(new PreguntaSugeridaIA.Ponderacion(ordenados.get(i).id(), valor.doubleValue()));
        }
        return resultado;
    }
}
