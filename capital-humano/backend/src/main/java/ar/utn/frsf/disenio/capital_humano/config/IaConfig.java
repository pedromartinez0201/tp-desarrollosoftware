package ar.utn.frsf.disenio.capital_humano.config;

import ar.utn.frsf.disenio.capital_humano.ia.GeneradorPreguntaApiIA;
import ar.utn.frsf.disenio.capital_humano.ia.GeneradorPreguntaIA;
import ar.utn.frsf.disenio.capital_humano.ia.GeneradorPreguntaSimulado;
import java.net.http.HttpClient;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

/** CU033: elige qué {@link GeneradorPreguntaIA} usa el sistema según haya o no API key. */
@Configuration
public class IaConfig {

    private static final Logger log = LoggerFactory.getLogger(IaConfig.class);

    @Bean
    public GeneradorPreguntaIA generadorPreguntaIA(IaProperties propiedades, ObjectProvider<JsonMapper> jsonMapper) {
        if (!propiedades.tieneApiKey()) {
            log.warn("CU033: no hay IA_API_KEY configurada (archivo .env); se usa el generador simulado, sin IA");
            return new GeneradorPreguntaSimulado();
        }

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(httpClient);
        fabrica.setReadTimeout(Duration.ofSeconds(propiedades.getTimeoutSegundos()));

        log.info("CU033: generación de preguntas con el modelo {} en {}",
                propiedades.getModelo(), propiedades.getBaseUrl());
        return new GeneradorPreguntaApiIA(
                propiedades,
                jsonMapper.getIfAvailable(() -> JsonMapper.builder().build()),
                RestClient.builder().requestFactory(fabrica));
    }
}
