package ar.utn.frsf.disenio.capital_humano.ia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import ar.utn.frsf.disenio.capital_humano.config.IaProperties;
import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ServicioIAException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

/** CU033: cliente de la API "chat/completions" contra un servidor HTTP simulado. */
class GeneradorPreguntaApiIATest {

    private static final String URL = "https://ia.ejemplo/v1/chat/completions";

    private static final SolicitudPreguntaIA SOLICITUD = new SolicitudPreguntaIA(
            "Lealtad", "Compromiso con la organizacion",
            "Credibilidad", "Coherencia entre lo que dice y hace",
            List.of(new OpcionRespuestaDTO(7L, "Si / No", null, List.of(
                    new ItemOpcionDTO(70L, 1, "SI", null),
                    new ItemOpcionDTO(71L, 2, "NO", null)))),
            List.of("P-001: ¿Cumple lo que promete?"));

    private MockRestServiceServer servidor;
    private GeneradorPreguntaApiIA generador;

    @BeforeEach
    void crear() {
        IaProperties propiedades = new IaProperties();
        propiedades.setBaseUrl("https://ia.ejemplo/v1");   // sin "/" final: se agrega solo
        propiedades.setModelo("modelo-de-prueba");
        propiedades.setApiKey("clave-de-prueba");

        RestClient.Builder builder = RestClient.builder();
        servidor = MockRestServiceServer.bindTo(builder).build();
        generador = new GeneradorPreguntaApiIA(propiedades, JsonMapper.builder().build(), builder);
    }

    @Test
    void enviaElPedidoYLeeLaPreguntaDeLaRespuesta() {
        servidor.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer clave-de-prueba"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"model\":\"modelo-de-prueba\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("json_object")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Credibilidad")))
                .andRespond(withSuccess(respuestaChat("""
                        {"nombre": "Cumplimiento", "enunciado": "¿Cumple sus compromisos?", \
                        "descripcion": "Evalua credibilidad", "opcionRespuestaId": 7, \
                        "ponderaciones": [{"itemId": 70, "ponderacion": 10}, {"itemId": 71, "ponderacion": 0}]}"""),
                        MediaType.APPLICATION_JSON));

        PreguntaSugeridaIA sugerida = generador.generar(SOLICITUD);

        servidor.verify();
        assertThat(sugerida.nombre()).isEqualTo("Cumplimiento");
        assertThat(sugerida.opcionRespuestaId()).isEqualTo(7L);
        assertThat(sugerida.ponderaciones()).containsExactly(
                new PreguntaSugeridaIA.Ponderacion(70L, 10.0),
                new PreguntaSugeridaIA.Ponderacion(71L, 0.0));
    }

    @Test
    void aceptaElJsonEnvueltoEnUnBloqueDeCodigo() {
        servidor.expect(requestTo(URL)).andRespond(withSuccess(
                respuestaChat("```json\n{\"nombre\": \"N\", \"enunciado\": \"E\"}\n```"),
                MediaType.APPLICATION_JSON));

        assertThat(generador.generar(SOLICITUD).enunciado()).isEqualTo("E");
    }

    @Test
    void unErrorDelProveedorEsUnErrorDelServicioDeIA() {
        servidor.expect(requestTo(URL)).andRespond(withServerError());

        assertThatThrownBy(() -> generador.generar(SOLICITUD))
                .isInstanceOf(ServicioIAException.class)
                .hasMessageContaining("HTTP 500");
    }

    @Test
    void unContenidoQueNoEsJsonEsUnErrorDelServicioDeIA() {
        servidor.expect(requestTo(URL)).andRespond(withSuccess(
                respuestaChat("Lo siento, no puedo ayudar con eso."), MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> generador.generar(SOLICITUD))
                .isInstanceOf(ServicioIAException.class)
                .hasMessageContaining("formato");
    }

    @Test
    void unaRespuestaSinChoicesEsUnErrorDelServicioDeIA() {
        servidor.expect(requestTo(URL)).andRespond(withSuccess("{\"choices\": []}", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> generador.generar(SOLICITUD))
                .isInstanceOf(ServicioIAException.class);
    }

    @Test
    void elPromptIncluyeLosItemsYLasPreguntasExistentes() {
        String prompt = GeneradorPreguntaApiIA.armarPrompt(SOLICITUD);

        assertThat(prompt)
                .contains("Competencia: Lealtad (Compromiso con la organizacion)")
                .contains("- id 7: Si / No. Ítems: [itemId 70] SI, [itemId 71] NO")
                .contains("- P-001: ¿Cumple lo que promete?");
    }

    /** Respuesta de "chat/completions" con el texto dado como contenido del mensaje. */
    private static String respuestaChat(String contenido) {
        String escapado = JsonMapper.builder().build().writeValueAsString(contenido);
        return """
                {"choices": [{"index": 0, "finish_reason": "stop",
                  "message": {"role": "assistant", "content": %s}}]}""".formatted(escapado);
    }
}
