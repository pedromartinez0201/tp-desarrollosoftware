package ar.utn.frsf.disenio.capital_humano.ia;

import ar.utn.frsf.disenio.capital_humano.config.IaProperties;
import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ServicioIAException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * CU033 paso 3: invoca al servicio externo de IA. Usa el endpoint "chat/completions" del formato de
 * OpenAI, que también ofrecen Gemini, Groq y Ollama: se cambia de proveedor solo con IA_BASE_URL,
 * IA_MODELO e IA_API_KEY.
 */
public class GeneradorPreguntaApiIA implements GeneradorPreguntaIA {

    private static final Logger log = LoggerFactory.getLogger(GeneradorPreguntaApiIA.class);

    static final String INSTRUCCIONES_SISTEMA = """
            Eres un especialista en Recursos Humanos que redacta preguntas para evaluar competencias \
            laborales de candidatos mediante cuestionarios. Respondes únicamente con un objeto JSON \
            válido, sin texto adicional.""";

    private final RestClient restClient;
    private final JsonMapper jsonMapper;
    private final String urlChat;
    private final String modelo;

    public GeneradorPreguntaApiIA(IaProperties propiedades, JsonMapper jsonMapper, RestClient.Builder builder) {
        String base = propiedades.getBaseUrl().endsWith("/")
                ? propiedades.getBaseUrl()
                : propiedades.getBaseUrl() + "/";
        this.urlChat = base + "chat/completions";
        this.modelo = propiedades.getModelo();
        this.jsonMapper = jsonMapper;
        this.restClient = builder
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + propiedades.getApiKey())
                .build();
    }

    @Override
    public PreguntaSugeridaIA generar(SolicitudPreguntaIA solicitud) {
        PedidoChat pedido = new PedidoChat(
                modelo,
                List.of(new Mensaje("system", INSTRUCCIONES_SISTEMA),
                        new Mensaje("user", armarPrompt(solicitud))),
                Map.of("type", "json_object"));

        String cuerpo;
        try {
            cuerpo = restClient.post()
                    .uri(urlChat)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(jsonMapper.writeValueAsString(pedido))
                    .retrieve()
                    .body(String.class);
        } catch (RestClientResponseException e) {
            log.warn("CU033: el servicio de IA respondió HTTP {}: {}",
                    e.getStatusCode().value(), recortar(e.getResponseBodyAsString()));
            throw new ServicioIAException("el servicio respondió HTTP " + e.getStatusCode().value(), e);
        } catch (RestClientException e) {
            log.warn("CU033: no se pudo conectar con el servicio de IA: {}", e.getMessage());
            throw new ServicioIAException("no se pudo conectar con el servicio", e);
        }

        return interpretarRespuesta(cuerpo);
    }

    /** Extrae el JSON de la pregunta de la respuesta de "chat/completions". */
    PreguntaSugeridaIA interpretarRespuesta(String cuerpo) {
        try {
            RespuestaChat respuesta = jsonMapper.readValue(cuerpo, RespuestaChat.class);
            if (respuesta == null || respuesta.choices() == null || respuesta.choices().isEmpty()
                    || respuesta.choices().getFirst().message() == null
                    || respuesta.choices().getFirst().message().content() == null) {
                throw new ServicioIAException("la respuesta no tiene contenido");
            }
            String contenido = quitarBloqueDeCodigo(respuesta.choices().getFirst().message().content());
            return jsonMapper.readValue(contenido, PreguntaSugeridaIA.class);
        } catch (JacksonException e) {
            log.warn("CU033: la respuesta del servicio de IA no es un JSON válido: {}", recortar(cuerpo));
            throw new ServicioIAException("la respuesta no tiene el formato esperado", e);
        }
    }

    static String armarPrompt(SolicitudPreguntaIA s) {
        String opciones = s.opcionesRespuesta().stream()
                .map(o -> "- id " + o.id() + ": " + o.nombre()
                        + (o.descripcion() == null ? "" : " (" + o.descripcion() + ")")
                        + ". Ítems: " + describirItems(o))
                .collect(Collectors.joining("\n"));

        String existentes = s.preguntasExistentes().isEmpty()
                ? "(ninguna)"
                : s.preguntasExistentes().stream().map(p -> "- " + p).collect(Collectors.joining("\n"));

        return """
                Redacta UNA pregunta nueva para un cuestionario que responderán candidatos a un puesto.

                Competencia: %s%s
                Factor a evaluar: %s%s

                Opciones de respuesta disponibles (elige la más adecuada para tu pregunta):
                %s

                Preguntas que ya existen para este factor (no repitas su nombre ni su enunciado):
                %s

                Reglas:
                - "nombre": título corto que identifique la pregunta, de 60 caracteres como máximo.
                - "enunciado": la pregunta que leerá el candidato, en español, de 300 caracteres como máximo. \
                Debe poder responderse con los ítems de la opción de respuesta elegida.
                - "descripcion": qué evalúa la pregunta, de 300 caracteres como máximo.
                - "opcionRespuestaId": el id de una de las opciones de respuesta de la lista.
                - "ponderaciones": un elemento por CADA ítem de la opción elegida, con su "itemId" y su \
                "ponderacion". Las ponderaciones son números mayores o iguales a 0 que suman exactamente 10. \
                El ítem que mejor refleja el factor recibe el puntaje más alto.

                Responde solo con este JSON:
                {"nombre": "...", "enunciado": "...", "descripcion": "...", "opcionRespuestaId": 0, \
                "ponderaciones": [{"itemId": 0, "ponderacion": 0}]}
                """.formatted(
                s.competencia(), conDescripcion(s.descripcionCompetencia()),
                s.factor(), conDescripcion(s.descripcionFactor()),
                opciones, existentes);
    }

    private static String describirItems(OpcionRespuestaDTO opcion) {
        return opcion.items().stream()
                .sorted(Comparator.comparing(ItemOpcionDTO::orden))
                .map(i -> "[itemId " + i.id() + "] " + i.descripcion())
                .collect(Collectors.joining(", "));
    }

    private static String conDescripcion(String descripcion) {
        return descripcion == null || descripcion.isBlank() ? "" : " (" + descripcion + ")";
    }

    /** Algunos modelos envuelven el JSON en ```json ... ``` aunque se les pida que no. */
    static String quitarBloqueDeCodigo(String texto) {
        String t = texto.strip();
        if (t.startsWith("```")) {
            int inicio = t.indexOf('\n');
            int fin = t.lastIndexOf("```");
            if (inicio >= 0 && fin > inicio) {
                return t.substring(inicio + 1, fin).strip();
            }
        }
        return t;
    }

    private static String recortar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.length() > 500 ? texto.substring(0, 500) + "..." : texto;
    }

    // ---- Formato de la API "chat/completions" ----

    record PedidoChat(
            String model,
            List<Mensaje> messages,
            @JsonProperty("response_format") Map<String, String> responseFormat) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Mensaje(String role, String content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record RespuestaChat(List<Eleccion> choices) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Eleccion(Mensaje message) {
    }
}
