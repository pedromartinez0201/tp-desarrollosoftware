package ar.utn.frsf.disenio.capital_humano.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuración del servicio externo de IA (CU033). Se lee de application.properties con el prefijo
 * capitalhumano.ia, que a su vez toma IA_BASE_URL, IA_MODELO e IA_API_KEY del entorno (archivo .env).
 * Sirve cualquier API compatible con OpenAI: Gemini, Groq, Ollama, etc.
 */
@Component
@ConfigurationProperties(prefix = "capitalhumano.ia")
@Getter
@Setter
public class IaProperties {

    /** URL base de la API, terminada en "/" (por ejemplo https://generativelanguage.googleapis.com/v1beta/openai/). */
    private String baseUrl = "https://generativelanguage.googleapis.com/v1beta/openai/";

    private String modelo = "gemini-3.5-flash-lite";

    /** Sin API key se usa el generador simulado (no se llama a ninguna IA). */
    private String apiKey = "";

    private int timeoutSegundos = 45;

    public boolean tieneApiKey() {
        return apiKey != null && !apiKey.isBlank();
    }
}
