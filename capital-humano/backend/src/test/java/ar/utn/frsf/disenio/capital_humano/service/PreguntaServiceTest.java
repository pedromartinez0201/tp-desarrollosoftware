package ar.utn.frsf.disenio.capital_humano.service;

import ar.utn.frsf.disenio.capital_humano.dto.ItemOpcionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import ar.utn.frsf.disenio.capital_humano.dto.PreguntaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.CriterioBusquedaInvalidoException;
import ar.utn.frsf.disenio.capital_humano.exception.PreguntaNoEncontradaException;
import ar.utn.frsf.disenio.capital_humano.exception.RecursoNoEncontradoException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.ia.GeneradorPreguntaIA;
import ar.utn.frsf.disenio.capital_humano.mapper.OpcionRespuestaMapper;
import ar.utn.frsf.disenio.capital_humano.mapper.PreguntaMapper;
import ar.utn.frsf.disenio.capital_humano.model.Competencia;
import ar.utn.frsf.disenio.capital_humano.model.Factor;
import ar.utn.frsf.disenio.capital_humano.model.ItemOpcion;
import ar.utn.frsf.disenio.capital_humano.model.OpcionRespuesta;
import ar.utn.frsf.disenio.capital_humano.model.Pregunta;
import ar.utn.frsf.disenio.capital_humano.model.RegistroAuditoria;
import ar.utn.frsf.disenio.capital_humano.model.TipoPregunta;
import ar.utn.frsf.disenio.capital_humano.repository.FactorRepository;
import ar.utn.frsf.disenio.capital_humano.repository.OpcionRespuestaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.PreguntaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.RegistroAuditoriaRepository;
import ar.utn.frsf.disenio.capital_humano.service.strategy.EstrategiaEscala;
import ar.utn.frsf.disenio.capital_humano.service.strategy.EstrategiaOpcionMultiple;
import ar.utn.frsf.disenio.capital_humano.service.strategy.EstrategiaTipoPregunta;
import ar.utn.frsf.disenio.capital_humano.service.strategy.EstrategiaVerdaderoFalso;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreguntaServiceTest {

    @Mock
    private PreguntaRepository preguntaRepository;

    @Mock
    private FactorRepository factorRepository;

    @Mock
    private OpcionRespuestaRepository opcionRespuestaRepository;

    @Mock
    private RegistroAuditoriaRepository registroAuditoriaRepository;

    @Mock
    private Competencia competenciaMock;

    @Mock
    private GeneradorPreguntaIA generadorPreguntaIA;

    private PreguntaService service;
    private Factor factorBase;
    private OpcionRespuesta opcionVF;
    private OpcionRespuesta opcionEscala;

    @BeforeEach
    void setUp() {
        List<EstrategiaTipoPregunta> estrategias = List.of(
                new EstrategiaVerdaderoFalso(),
                new EstrategiaEscala(),
                new EstrategiaOpcionMultiple()
        );

        service = new PreguntaService(
                preguntaRepository,
                factorRepository,
                opcionRespuestaRepository,
                registroAuditoriaRepository,
                new PreguntaMapper(),
                estrategias,
                new OpcionRespuestaMapper(),
                generadorPreguntaIA
        );

        lenient().when(competenciaMock.getNombre()).thenReturn("COMUNICACIÓN");

        factorBase = new Factor();
        factorBase.setId(1L);
        factorBase.setNombre("ESCUCHA ACTIVA");
        factorBase.setCompetencia(competenciaMock);

        opcionVF = crearOpcionRespuesta(10L, "VERDADERO / FALSO", "Dos opciones", List.of(
                crearItem(101L, 1, "VERDADERO"),
                crearItem(102L, 2, "FALSO")
        ));

        opcionEscala = crearOpcionRespuesta(20L, "ESCALA LIKERT", "Tres niveles", List.of(
                crearItem(201L, 1, "BAJO"),
                crearItem(202L, 2, "MEDIO"),
                crearItem(203L, 3, "ALTO")
        ));
    }

    // =========================================================================
    // CU 020: Búsqueda y consulta de preguntas
    // =========================================================================
    @Nested
    class BuscarYObtenerTests {

        @Test
        void buscarPreguntasPorFiltros_conAlMenosUnCriterio_normalizaYRetornaDTOs() {
            Pregunta p = crearPreguntaExistente(5L, "PREGUNTA 1", "¿Escucha activamente?", opcionVF);
            when(preguntaRepository.buscarPreguntasPorFiltros("Comunicacion", "", "Pregunta"))
                    .thenReturn(List.of(p));

            List<PreguntaDTO> resultado = service.buscarPreguntasPorFiltros("  Comunicacion ", null, " Pregunta ");

            assertEquals(1, resultado.size());
            assertEquals(5L, resultado.getFirst().id());
            assertEquals("PREGUNTA 1", resultado.getFirst().nombre());
            assertEquals("COMUNICACIÓN", resultado.getFirst().competenciaNombre());
        }

        @Test
        void buscarPreguntasPorFiltros_sinCriterios_lanzaCriterioBusquedaInvalido() {
            assertThrows(
                    CriterioBusquedaInvalidoException.class,
                    () -> service.buscarPreguntasPorFiltros(null, "   ", "")
            );
            verify(preguntaRepository, never()).buscarPreguntasPorFiltros(any(), any(), any());
        }

        @Test
        void obtenerPorId_existente_retornaPreguntaDTO() {
            Pregunta p = crearPreguntaExistente(7L, "RESOLUCIÓN", "¿Cómo resuelve conflictos?", opcionVF);
            when(preguntaRepository.findById(7L)).thenReturn(Optional.of(p));

            PreguntaDTO dto = service.obtenerPorId(7L);

            assertNotNull(dto);
            assertEquals(7L, dto.id());
            assertEquals("RESOLUCIÓN", dto.nombre());
            assertEquals(2, dto.opcionRespuesta().items().size());
        }

        @Test
        void obtenerPorId_inexistente_lanzaPreguntaNoEncontrada() {
            when(preguntaRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(PreguntaNoEncontradaException.class, () -> service.obtenerPorId(99L));
        }
    }

    // =========================================================================
    // CU 021: Dar de alta pregunta
    // =========================================================================
    @Nested
    class DarAltaTests {

        @Test
        void darAlta_flujoPrincipal_estrategiaPorDefectoVF_guardaEnMayusculas() {
            PreguntaDTO entrada = new PreguntaDTO(
                    null,
                    1L,
                    null,
                    null,
                    "  escucha empática ",
                    "  ¿demuestra empatía al conversar? ",
                    "   ",
                    null, // Infiere VERDADERO_FALSO por tener 2 ítems
                    new OpcionRespuestaDTO(10L, null, null, List.of(
                            new ItemOpcionDTO(101L, 1, "VERDADERO", 10.0),
                            new ItemOpcionDTO(102L, 2, "FALSO", 0.0)
                    ))
            );

            when(factorRepository.findById(1L)).thenReturn(Optional.of(factorBase));
            when(opcionRespuestaRepository.findById(10L)).thenReturn(Optional.of(opcionVF));
            when(preguntaRepository.existePorNombre(1L, "ESCUCHA EMPÁTICA")).thenReturn(false);
            when(preguntaRepository.existePorEnunciado(1L, "¿DEMUESTRA EMPATÍA AL CONVERSAR?")).thenReturn(false);
            when(preguntaRepository.save(any(Pregunta.class))).thenAnswer(inv -> {
                Pregunta guardada = inv.getArgument(0);
                guardada.setId(50L);
                return guardada;
            });

            PreguntaDTO resultado = service.darAlta(entrada);

            assertNotNull(resultado);
            assertEquals(50L, resultado.id());
            assertEquals("ESCUCHA EMPÁTICA", resultado.nombre());
            assertEquals("¿DEMUESTRA EMPATÍA AL CONVERSAR?", resultado.enunciado());
            assertNull(resultado.descripcion());
            assertEquals(TipoPregunta.VERDADERO_FALSO, resultado.tipo());
            assertEquals(2, resultado.opcionRespuesta().items().size());
            verify(preguntaRepository, times(1)).save(any(Pregunta.class));
        }

        @Test
        void darAlta_tipoExplicitoOpcionMultiple_conDescripcion_guardaCorrectamente() {
            PreguntaDTO entrada = new PreguntaDTO(
                    null,
                    1L,
                    null,
                    null,
                    "priorización",
                    "¿qué acción prioriza?",
                    "evalúa criterio",
                    TipoPregunta.OPCION_MULTIPLE,
                    new OpcionRespuestaDTO(20L, null, null, List.of(
                            new ItemOpcionDTO(201L, 1, "BAJO", 0.0),
                            new ItemOpcionDTO(202L, 2, "MEDIO", 3.0),
                            new ItemOpcionDTO(203L, 3, "ALTO", 7.0)
                    ))
            );

            when(factorRepository.findById(1L)).thenReturn(Optional.of(factorBase));
            when(opcionRespuestaRepository.findById(20L)).thenReturn(Optional.of(opcionEscala));
            when(preguntaRepository.existePorNombre(1L, "PRIORIZACIÓN")).thenReturn(false);
            when(preguntaRepository.existePorEnunciado(1L, "¿QUÉ ACCIÓN PRIORIZA?")).thenReturn(false);
            when(preguntaRepository.save(any(Pregunta.class))).thenAnswer(inv -> {
                Pregunta guardada = inv.getArgument(0);
                guardada.setId(51L);
                return guardada;
            });

            PreguntaDTO resultado = service.darAlta(entrada);

            assertEquals(TipoPregunta.OPCION_MULTIPLE, resultado.tipo());
            assertEquals("EVALÚA CRITERIO", resultado.descripcion());
        }

        @Test
        void darAlta_dtoNulo_lanzaSolicitudInvalida() {
            assertThrows(SolicitudInvalidaException.class, () -> service.darAlta(null));
            verify(preguntaRepository, never()).save(any());
        }

        @Test
        void darAlta_flujo5A_camposObligatoriosFaltantes_lanzaSolicitudInvalida() {
            PreguntaDTO entrada = new PreguntaDTO(
                    null, null, null, null, "", "   ", null, null, null
            );

            SolicitudInvalidaException ex = assertThrows(
                    SolicitudInvalidaException.class,
                    () -> service.darAlta(entrada)
            );
            assertTrue(ex.getMessage().contains("campos obligatorios"));
            verify(preguntaRepository, never()).save(any());
        }

        @Test
        void darAlta_flujo5A_itemConPonderacionNula_lanzaSolicitudInvalida() {
            PreguntaDTO entrada = new PreguntaDTO(
                    null,
                    1L,
                    null,
                    null,
                    "NOMBRE",
                    "ENUNCIADO",
                    null,
                    null,
                    new OpcionRespuestaDTO(10L, null, null, List.of(
                            new ItemOpcionDTO(101L, 1, "VERDADERO", 10.0),
                            new ItemOpcionDTO(102L, 2, "FALSO", null)
                    ))
            );

            assertThrows(SolicitudInvalidaException.class, () -> service.darAlta(entrada));
        }

        @Test
        void darAlta_flujo5B_longitudMaximaExcedida_lanzaSolicitudInvalida() {
            String nombreLargo = "A".repeat(101);
            String enunciadoLargo = "B".repeat(501);
            String descripcionLarga = "C".repeat(501);

            PreguntaDTO entrada = new PreguntaDTO(
                    null,
                    1L,
                    null,
                    null,
                    nombreLargo,
                    enunciadoLargo,
                    descripcionLarga,
                    null,
                    new OpcionRespuestaDTO(10L, null, null, List.of(
                            new ItemOpcionDTO(101L, 1, "VERDADERO", 10.0),
                            new ItemOpcionDTO(102L, 2, "FALSO", 0.0)
                    ))
            );

            SolicitudInvalidaException ex = assertThrows(
                    SolicitudInvalidaException.class,
                    () -> service.darAlta(entrada)
            );
            assertTrue(ex.getMessage().contains("longitud máxima"));
        }

        @Test
        void darAlta_ponderacionesNoSumanDiezONegativas_lanzaSolicitudInvalida() {
            PreguntaDTO sumaIncorrecta = new PreguntaDTO(
                    null,
                    1L,
                    null,
                    null,
                    "NOMBRE",
                    "ENUNCIADO",
                    null,
                    null,
                    new OpcionRespuestaDTO(10L, null, null, List.of(
                            new ItemOpcionDTO(101L, 1, "VERDADERO", 4.0),
                            new ItemOpcionDTO(102L, 2, "FALSO", 4.0)
                    ))
            );

            PreguntaDTO ponderacionNegativa = new PreguntaDTO(
                    null,
                    1L,
                    null,
                    null,
                    "NOMBRE",
                    "ENUNCIADO",
                    null,
                    null,
                    new OpcionRespuestaDTO(10L, null, null, List.of(
                            new ItemOpcionDTO(101L, 1, "VERDADERO", 12.0),
                            new ItemOpcionDTO(102L, 2, "FALSO", -2.0)
                    ))
            );

            assertThrows(SolicitudInvalidaException.class, () -> service.darAlta(sumaIncorrecta));
            assertThrows(SolicitudInvalidaException.class, () -> service.darAlta(ponderacionNegativa));
        }

        @Test
        void darAlta_factorNoEncontrado_lanzaRecursoNoEncontrado() {
            PreguntaDTO entrada = crearDtoValido(999L, 10L);
            when(factorRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RecursoNoEncontradoException.class, () -> service.darAlta(entrada));
        }

        @Test
        void darAlta_opcionRespuestaNoEncontrada_lanzaRecursoNoEncontrado() {
            PreguntaDTO entrada = crearDtoValido(1L, 999L);
            when(factorRepository.findById(1L)).thenReturn(Optional.of(factorBase));
            when(opcionRespuestaRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RecursoNoEncontradoException.class, () -> service.darAlta(entrada));
        }

        @Test
        void darAlta_cantidadItemsNoCoincideConOpcion_lanzaSolicitudInvalida() {
            PreguntaDTO entrada = new PreguntaDTO(
                    null,
                    1L,
                    null,
                    null,
                    "NOMBRE",
                    "ENUNCIADO",
                    null,
                    null,
                    new OpcionRespuestaDTO(20L, null, null, List.of(
                            new ItemOpcionDTO(201L, 1, "BAJO", 5.0),
                            new ItemOpcionDTO(202L, 2, "MEDIO", 5.0)
                    )) // opcionEscala tiene 3 ítems, pero se envían 2
            );

            when(factorRepository.findById(1L)).thenReturn(Optional.of(factorBase));
            when(opcionRespuestaRepository.findById(20L)).thenReturn(Optional.of(opcionEscala));

            assertThrows(SolicitudInvalidaException.class, () -> service.darAlta(entrada));
        }

        @Test
        void darAlta_flujo5C1_nombreDuplicadoEnFactor_lanzaConflicto() {
            PreguntaDTO entrada = crearDtoValido(1L, 10L);
            when(factorRepository.findById(1L)).thenReturn(Optional.of(factorBase));
            when(opcionRespuestaRepository.findById(10L)).thenReturn(Optional.of(opcionVF));
            when(preguntaRepository.existePorNombre(1L, "NOMBRE")).thenReturn(true);

            assertThrows(ConflictoException.class, () -> service.darAlta(entrada));
            verify(preguntaRepository, never()).save(any());
        }

        @Test
        void darAlta_flujo5C2_enunciadoDuplicadoEnFactor_lanzaConflicto() {
            PreguntaDTO entrada = crearDtoValido(1L, 10L);
            when(factorRepository.findById(1L)).thenReturn(Optional.of(factorBase));
            when(opcionRespuestaRepository.findById(10L)).thenReturn(Optional.of(opcionVF));
            when(preguntaRepository.existePorNombre(1L, "NOMBRE")).thenReturn(false);
            when(preguntaRepository.existePorEnunciado(1L, "ENUNCIADO")).thenReturn(true);

            assertThrows(ConflictoException.class, () -> service.darAlta(entrada));
            verify(preguntaRepository, never()).save(any());
        }

        @Test
        void darAlta_tipoEscalaConMenosDeTresItems_lanzaSolicitudInvalida() {
            PreguntaDTO entrada = new PreguntaDTO(
                    null,
                    1L,
                    null,
                    null,
                    "NOMBRE",
                    "ENUNCIADO",
                    null,
                    TipoPregunta.ESCALA,
                    new OpcionRespuestaDTO(10L, null, null, List.of(
                            new ItemOpcionDTO(101L, 1, "VERDADERO", 10.0),
                            new ItemOpcionDTO(102L, 2, "FALSO", 0.0)
                    ))
            );

            when(factorRepository.findById(1L)).thenReturn(Optional.of(factorBase));
            when(opcionRespuestaRepository.findById(10L)).thenReturn(Optional.of(opcionVF));
            when(preguntaRepository.existePorNombre(1L, "NOMBRE")).thenReturn(false);
            when(preguntaRepository.existePorEnunciado(1L, "ENUNCIADO")).thenReturn(false);

            assertThrows(SolicitudInvalidaException.class, () -> service.darAlta(entrada));
        }

        @Test
        void darAlta_itemIdNoCorrespondeAOpcion_lanzaSolicitudInvalida() {
            PreguntaDTO entrada = new PreguntaDTO(
                    null,
                    1L,
                    null,
                    null,
                    "NOMBRE",
                    "ENUNCIADO",
                    null,
                    null,
                    new OpcionRespuestaDTO(10L, null, null, List.of(
                            new ItemOpcionDTO(101L, 1, "VERDADERO", 10.0),
                            new ItemOpcionDTO(999L, 2, "INEXISTENTE", 0.0)
                    ))
            );

            when(factorRepository.findById(1L)).thenReturn(Optional.of(factorBase));
            when(opcionRespuestaRepository.findById(10L)).thenReturn(Optional.of(opcionVF));
            when(preguntaRepository.existePorNombre(1L, "NOMBRE")).thenReturn(false);
            when(preguntaRepository.existePorEnunciado(1L, "ENUNCIADO")).thenReturn(false);

            assertThrows(SolicitudInvalidaException.class, () -> service.darAlta(entrada));
        }
    }

    // =========================================================================
    // CU 022: Modificar pregunta
    // =========================================================================
    @Nested
    class ModificarTests {

        @Test
        void modificar_flujoPrincipal_actualizaDatosYPonderaciones() {
            Pregunta existente = crearPreguntaExistente(15L, "NOMBRE VIEJO", "ENUNCIADO VIEJO", opcionVF);
            when(preguntaRepository.findById(15L)).thenReturn(Optional.of(existente));
            when(opcionRespuestaRepository.findById(20L)).thenReturn(Optional.of(opcionEscala));
            when(preguntaRepository.existePorNombreExcluyendoId(1L, "NOMBRE NUEVO", 15L)).thenReturn(false);
            when(preguntaRepository.existePorEnunciadoExcluyendoId(1L, "ENUNCIADO NUEVO", 15L)).thenReturn(false);
            when(preguntaRepository.save(any(Pregunta.class))).thenAnswer(inv -> inv.getArgument(0));

            PreguntaDTO entrada = new PreguntaDTO(
                    15L,
                    1L,
                    null,
                    null,
                    "  nombre nuevo ",
                    "  enunciado nuevo ",
                    " nueva desc ",
                    null, // Infiere ESCALA al tener 3 ítems
                    new OpcionRespuestaDTO(20L, null, null, List.of(
                            new ItemOpcionDTO(201L, 1, "BAJO", 1.0),
                            new ItemOpcionDTO(202L, 2, "MEDIO", 4.0),
                            new ItemOpcionDTO(203L, 3, "ALTO", 5.0)
                    ))
            );

            PreguntaDTO resultado = service.modificar(15L, entrada);

            assertEquals("NOMBRE NUEVO", resultado.nombre());
            assertEquals("ENUNCIADO NUEVO", resultado.enunciado());
            assertEquals("NUEVA DESC", resultado.descripcion());
            assertEquals(TipoPregunta.ESCALA, resultado.tipo());
            assertEquals(3, resultado.opcionRespuesta().items().size());
            verify(preguntaRepository, times(1)).save(existente);
        }

        @Test
        void modificar_preguntaInexistente_lanzaPreguntaNoEncontrada() {
            when(preguntaRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(
                    PreguntaNoEncontradaException.class,
                    () -> service.modificar(99L, crearDtoValido(1L, 10L))
            );
        }

        @Test
        void modificar_dtoNuloOFaltantes_lanzaSolicitudInvalida() {
            assertThrows(SolicitudInvalidaException.class, () -> service.modificar(15L, null));

            Pregunta existente = crearPreguntaExistente(15L, "N", "E", opcionVF);
            when(preguntaRepository.findById(15L)).thenReturn(Optional.of(existente));

            PreguntaDTO sinDatos = new PreguntaDTO(15L, 1L, null, null, "", "", null, null, null);
            assertThrows(SolicitudInvalidaException.class, () -> service.modificar(15L, sinDatos));
        }

        @Test
        void modificar_flujo2C_nombreOEnunciadoDuplicadoExcluyendoMismaPregunta_lanzaConflicto() {
            Pregunta existente = crearPreguntaExistente(15L, "VIEJO", "VIEJO", opcionVF);
            PreguntaDTO entrada = crearDtoValido(1L, 10L);

            when(preguntaRepository.findById(15L)).thenReturn(Optional.of(existente));
            when(opcionRespuestaRepository.findById(10L)).thenReturn(Optional.of(opcionVF));
            when(preguntaRepository.existePorNombreExcluyendoId(1L, "NOMBRE", 15L)).thenReturn(true);

            assertThrows(ConflictoException.class, () -> service.modificar(15L, entrada));

            when(preguntaRepository.existePorNombreExcluyendoId(1L, "NOMBRE", 15L)).thenReturn(false);
            when(preguntaRepository.existePorEnunciadoExcluyendoId(1L, "ENUNCIADO", 15L)).thenReturn(true);

            assertThrows(ConflictoException.class, () -> service.modificar(15L, entrada));
            verify(preguntaRepository, never()).save(any());
        }
    }

    // =========================================================================
    // CU 023: Dar de baja pregunta
    // =========================================================================
    @Nested
    class DarBajaTests {

        @Test
        void darBaja_preguntaExistente_invocaDeleteYRegistraAuditoriaPorDefecto() {
            Pregunta existente = crearPreguntaExistente(12L, "BAJA", "¿Eliminar?", opcionVF);
            when(preguntaRepository.findById(12L)).thenReturn(Optional.of(existente));

            service.darBaja(12L);

            verify(preguntaRepository, times(1)).delete(existente);

            ArgumentCaptor<RegistroAuditoria> captor = ArgumentCaptor.forClass(RegistroAuditoria.class);
            verify(registroAuditoriaRepository, times(1)).save(captor.capture());

            RegistroAuditoria registro = captor.getValue();
            assertEquals("BAJA_LOGICA", registro.getAccion());
            assertEquals("PREGUNTA", registro.getEntidad());
            assertEquals(12L, registro.getEntidadId());
            assertEquals("ESCUCHA ACTIVA - BAJA", registro.getDetalle());
            assertEquals("Consultor", registro.getUsuario());
            assertNotNull(registro.getFechaHora());
        }

        @Test
        void darBaja_conUsuarioEspecifico_registraAuditoriaConUsuario() {
            Pregunta existente = crearPreguntaExistente(12L, "BAJA", "¿Eliminar?", opcionVF);
            when(preguntaRepository.findById(12L)).thenReturn(Optional.of(existente));

            service.darBaja(12L, "  Pedro Martínez  ");

            ArgumentCaptor<RegistroAuditoria> captor = ArgumentCaptor.forClass(RegistroAuditoria.class);
            verify(registroAuditoriaRepository, times(1)).save(captor.capture());
            assertEquals("Pedro Martínez", captor.getValue().getUsuario());
        }

        @Test
        void darBaja_preguntaInexistente_lanzaPreguntaNoEncontrada() {
            when(preguntaRepository.findById(404L)).thenReturn(Optional.empty());

            assertThrows(PreguntaNoEncontradaException.class, () -> service.darBaja(404L));
            verify(preguntaRepository, never()).delete(any());
            verify(registroAuditoriaRepository, never()).save(any());
        }
    }

    // =========================================================================
    // Métodos auxiliares (Fixtures)
    // =========================================================================
    private ItemOpcion crearItem(Long id, int orden, String descripcion) {
        ItemOpcion item = new ItemOpcion();
        item.setId(id);
        item.setOrden(orden);
        item.setDescripcion(descripcion);
        return item;
    }

    private OpcionRespuesta crearOpcionRespuesta(Long id, String nombre, String desc, List<ItemOpcion> items) {
        OpcionRespuesta opcion = new OpcionRespuesta();
        opcion.setId(id);
        opcion.setNombre(nombre);
        opcion.setDescripcion(desc);
        items.forEach(opcion::agregarItem);
        return opcion;
    }

    private Pregunta crearPreguntaExistente(Long id, String nombre, String enunciado, OpcionRespuesta opcion) {
        Pregunta p = new Pregunta();
        p.setId(id);
        p.setFactor(factorBase);
        p.setNombre(nombre);
        p.setEnunciado(enunciado);
        p.setTipo(TipoPregunta.VERDADERO_FALSO);
        p.setOpcionRespuesta(opcion);
        p.agregarPonderacion(opcion.getItems().get(0), 10.0);
        p.agregarPonderacion(opcion.getItems().get(1), 0.0);
        return p;
    }

    private PreguntaDTO crearDtoValido(Long factorId, Long opcionId) {
        return new PreguntaDTO(
                null,
                factorId,
                null,
                null,
                "NOMBRE",
                "ENUNCIADO",
                null,
                null,
                new OpcionRespuestaDTO(opcionId, null, null, List.of(
                        new ItemOpcionDTO(101L, 1, "VERDADERO", 10.0),
                        new ItemOpcionDTO(102L, 2, "FALSO", 0.0)
                ))
        );
    }
}