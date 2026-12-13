package ar.utn.frsf.disenio.capital_humano.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import ar.utn.frsf.disenio.capital_humano.dto.PreguntaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.RecursoNoEncontradoException;
import ar.utn.frsf.disenio.capital_humano.exception.ServicioIAException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.ia.GeneradorPreguntaIA;
import ar.utn.frsf.disenio.capital_humano.ia.PreguntaSugeridaIA;
import ar.utn.frsf.disenio.capital_humano.ia.SolicitudPreguntaIA;
import ar.utn.frsf.disenio.capital_humano.model.Factor;
import ar.utn.frsf.disenio.capital_humano.model.TipoPregunta;
import ar.utn.frsf.disenio.capital_humano.repository.FactorRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

/** CU033 contra los datos de data.sql, con el servicio de IA reemplazado por un mock. */
@SpringBootTest(properties = "capitalhumano.ia.api-key=")
@ActiveProfiles("test")
@Transactional
class PreguntaServiceGenerarIATest {

    @Autowired
    private PreguntaService preguntaService;

    @Autowired
    private FactorRepository factorRepository;

    @Autowired
    private OpcionRespuestaService opcionRespuestaService;

    @MockitoBean
    private GeneradorPreguntaIA generador;

    private Factor compromiso;      // Lealtad > Compromiso Institucional (tiene P-001 y P-002)
    private OpcionRespuestaDTO likert;

    @BeforeEach
    void cargarDatos() {
        compromiso = factorRepository.findAll().stream()
                .filter(f -> f.getNombre().equals("Compromiso Institucional"))
                .findFirst().orElseThrow();
        likert = opcionRespuestaService.listarActivas().stream()
                .filter(o -> o.nombre().equals("Escala Likert 1 a 5"))
                .findFirst().orElseThrow();
    }

    @Test
    void devuelveLaPreguntaSugeridaEnMayusculasConOpcionYPonderaciones() {
        when(generador.generar(any())).thenReturn(new PreguntaSugeridaIA(
                "Respeto de normas", "¿Respeta las normas internas?", "Evalúa el apego a las normas",
                likert.id(), ponderaciones(likert, 0.0, 1.0, 2.0, 3.0, 4.0)));

        PreguntaDTO dto = preguntaService.generarPreguntaConIA(competenciaId(), compromiso.getId());

        assertThat(dto.id()).isNull();
        assertThat(dto.factorId()).isEqualTo(compromiso.getId());
        assertThat(dto.competenciaNombre()).isEqualTo("Lealtad");
        assertThat(dto.nombre()).isEqualTo("RESPETO DE NORMAS");
        assertThat(dto.enunciado()).isEqualTo("¿RESPETA LAS NORMAS INTERNAS?");
        assertThat(dto.descripcion()).isEqualTo("EVALÚA EL APEGO A LAS NORMAS");
        assertThat(dto.tipo()).isEqualTo(TipoPregunta.ESCALA);
        assertThat(dto.opcionRespuesta().id()).isEqualTo(likert.id());
        assertThat(dto.opcionRespuesta().items()).extracting(ItemOpcionDTO::ponderacion)
                .containsExactly(0.0, 1.0, 2.0, 3.0, 4.0);
    }

    @Test
    void leEnviaALaIACompetenciaFactorOpcionesYPreguntasExistentes() {
        when(generador.generar(any())).thenReturn(new PreguntaSugeridaIA(
                "N", "E", null, likert.id(), List.of()));

        preguntaService.generarPreguntaConIA(competenciaId(), compromiso.getId());

        ArgumentCaptor<SolicitudPreguntaIA> captor = ArgumentCaptor.forClass(SolicitudPreguntaIA.class);
        verify(generador).generar(captor.capture());
        SolicitudPreguntaIA solicitud = captor.getValue();
        assertThat(solicitud.competencia()).isEqualTo("Lealtad");
        assertThat(solicitud.factor()).isEqualTo("Compromiso Institucional");
        assertThat(solicitud.descripcionFactor()).isEqualTo("Sentido de pertenencia");
        assertThat(solicitud.opcionesRespuesta()).extracting(OpcionRespuestaDTO::nombre)
                .contains("Escala Likert 1 a 5", "Si / No", "Verdadero / Falso");
        assertThat(solicitud.preguntasExistentes()).hasSize(2)
                .allSatisfy(p -> assertThat(p).startsWith("P-00"));
    }

    @Test
    void sinCompetenciaNiFactorDetallaTodasLasOmisiones() {
        assertThatThrownBy(() -> preguntaService.generarPreguntaConIA(null, null))
                .isInstanceOfSatisfying(SolicitudInvalidaException.class, e ->
                        assertThat(e.getDetalles()).containsExactly("Competencia", "Factor"));
        verifyNoInteractions(generador);
    }

    @Test
    void rechazaUnFactorDeOtraCompetencia() {
        Long otraCompetencia = factorRepository.findAll().stream()
                .filter(f -> f.getNombre().equals("Delegacion"))
                .findFirst().orElseThrow()
                .getCompetencia().getId();

        assertThatThrownBy(() -> preguntaService.generarPreguntaConIA(otraCompetencia, compromiso.getId()))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("no pertenece");
        verifyNoInteractions(generador);
    }

    @Test
    void rechazaUnFactorInexistente() {
        assertThatThrownBy(() -> preguntaService.generarPreguntaConIA(competenciaId(), 999_999L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void siLaOpcionNoExisteLaDejaSinSeleccionar() {
        when(generador.generar(any())).thenReturn(new PreguntaSugeridaIA(
                "N", "E", "D", 999_999L, List.of()));

        PreguntaDTO dto = preguntaService.generarPreguntaConIA(competenciaId(), compromiso.getId());

        assertThat(dto.nombre()).isEqualTo("N");
        assertThat(dto.opcionRespuesta()).isNull();
        assertThat(dto.tipo()).isNull();
    }

    @Test
    void siLasPonderacionesNoSumanDiezLasDejaVacias() {
        when(generador.generar(any())).thenReturn(new PreguntaSugeridaIA(
                "N", "E", "D", likert.id(), ponderaciones(likert, 1.0, 1.0, 1.0, 1.0, 1.0)));

        PreguntaDTO dto = preguntaService.generarPreguntaConIA(competenciaId(), compromiso.getId());

        assertThat(dto.opcionRespuesta().id()).isEqualTo(likert.id());
        assertThat(dto.opcionRespuesta().items()).extracting(ItemOpcionDTO::ponderacion)
                .containsOnlyNulls();
    }

    @Test
    void siFaltaLaPonderacionDeUnItemLasDejaVacias() {
        List<PreguntaSugeridaIA.Ponderacion> incompletas =
                ponderaciones(likert, 0.0, 2.0, 3.0, 5.0, 0.0).subList(0, 4);
        when(generador.generar(any())).thenReturn(new PreguntaSugeridaIA(
                "N", "E", "D", likert.id(), incompletas));

        PreguntaDTO dto = preguntaService.generarPreguntaConIA(competenciaId(), compromiso.getId());

        assertThat(dto.opcionRespuesta().items()).extracting(ItemOpcionDTO::ponderacion)
                .containsOnlyNulls();
    }

    @Test
    void recortaLosTextosALaLongitudMaxima() {
        when(generador.generar(any())).thenReturn(new PreguntaSugeridaIA(
                "n".repeat(150), "e".repeat(600), "d".repeat(600), likert.id(), List.of()));

        PreguntaDTO dto = preguntaService.generarPreguntaConIA(competenciaId(), compromiso.getId());

        assertThat(dto.nombre()).hasSize(100);
        assertThat(dto.enunciado()).hasSize(500);
        assertThat(dto.descripcion()).hasSize(500);
    }

    @Test
    void unaRespuestaSinEnunciadoEsUnErrorDelServicio() {
        when(generador.generar(any())).thenReturn(new PreguntaSugeridaIA(
                "N", "  ", "D", likert.id(), List.of()));

        assertThatThrownBy(() -> preguntaService.generarPreguntaConIA(competenciaId(), compromiso.getId()))
                .isInstanceOf(ServicioIAException.class);
    }

    @Test
    void propagaElErrorDeConexionConLaIA() {
        when(generador.generar(any())).thenThrow(new ServicioIAException("sin conexión"));

        assertThatThrownBy(() -> preguntaService.generarPreguntaConIA(competenciaId(), compromiso.getId()))
                .isInstanceOf(ServicioIAException.class)
                .hasMessageStartingWith(ServicioIAException.MENSAJE);
    }

    private Long competenciaId() {
        return compromiso.getCompetencia().getId();
    }

    private static List<PreguntaSugeridaIA.Ponderacion> ponderaciones(OpcionRespuestaDTO opcion, Double... valores) {
        List<ItemOpcionDTO> items = opcion.items();
        return java.util.stream.IntStream.range(0, valores.length)
                .mapToObj(i -> new PreguntaSugeridaIA.Ponderacion(items.get(i).id(), valores[i]))
                .toList();
    }
}
