package ar.utn.frsf.disenio.capital_humano.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ar.utn.frsf.disenio.capital_humano.config.CuestionarioProperties;
import ar.utn.frsf.disenio.capital_humano.dto.PuestoCompetenciasDTO;
import ar.utn.frsf.disenio.capital_humano.dto.PuestoDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.RecursoNoEncontradoException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.mapper.PuestoMapper;
import ar.utn.frsf.disenio.capital_humano.model.Competencia;
import ar.utn.frsf.disenio.capital_humano.model.Puesto;
import ar.utn.frsf.disenio.capital_humano.model.PuestoCompetencia;
import ar.utn.frsf.disenio.capital_humano.model.RegistroAuditoria;
import ar.utn.frsf.disenio.capital_humano.repository.CompetenciaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.EvaluacionRepository;
import ar.utn.frsf.disenio.capital_humano.repository.PreguntaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.PuestoCompetenciaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.PuestoRepository;
import ar.utn.frsf.disenio.capital_humano.repository.RegistroAuditoriaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PuestoServiceTest {

    @Mock
    private PuestoRepository puestoRepository;

    @Mock
    private PuestoCompetenciaRepository puestoCompetenciaRepository;

    @Mock
    private CompetenciaRepository competenciaRepository;

    @Mock
    private PreguntaRepository preguntaRepository;

    @Mock
    private EvaluacionRepository evaluacionRepository;

    @Mock
    private RegistroAuditoriaRepository registroAuditoriaRepository;

    @Mock
    private CuestionarioProperties parametros;

    @Spy
    private PuestoMapper puestoMapper = new PuestoMapper();

    @InjectMocks
    private PuestoService puestoService;

    // =========================================================================
    // 1. CU008 - BUSCAR PUESTOS
    // =========================================================================

    @Test
    @DisplayName("CU008: Normaliza los criterios de búsqueda y mapea los puestos encontrados a DTO")
    void buscar_conFiltros_normalizaYRetornaDTOs() {
        Puesto p1 = Puesto.builder()
                .id(1L)
                .codigo("P001")
                .nombre("DESARROLLADOR JAVA SENIOR")
                .descripcion("BACKEND SPRING BOOT")
                .empresa("TECH SOLUTIONS")
                .build();

        when(puestoRepository.buscarPorFiltros("P001", "java", ""))
                .thenReturn(List.of(p1));

        List<PuestoDTO> resultado = puestoService.buscar("  P001 ", " java ", null);

        assertEquals(1, resultado.size());
        assertEquals("P001", resultado.get(0).getCodigo());
        assertEquals("DESARROLLADOR JAVA SENIOR", resultado.get(0).getNombre());
        assertEquals("BACKEND SPRING BOOT", resultado.get(0).getDescripcion());
        assertEquals("TECH SOLUTIONS", resultado.get(0).getEmpresa());
        verify(puestoRepository).buscarPorFiltros("P001", "java", "");
    }

    // =========================================================================
    // 2. CU009 - DAR DE ALTA PUESTO
    // =========================================================================

    @Test
    @DisplayName("CU009: Crea el puesto normalizando textos a mayúsculas y asociando sus competencias")
    void darAlta_datosValidos_normalizaMayusculasYPersiste() {
        PuestoDTO entrada = PuestoDTO.builder()
                .codigo("  p010 ")
                .nombre(" arquitecto de software ")
                .descripcion(" diseño de sistemas distribuidos ")
                .empresa(" tech solutions ")
                .competencias(List.of(
                        PuestoDTO.CompetenciaPuestoDTO.builder().competenciaId(1L).ponderacion(9).build(),
                        PuestoDTO.CompetenciaPuestoDTO.builder().competenciaId(2L).ponderacion(7).build()
                ))
                .build();

        Competencia comp1 = crearCompetencia(1L, "LIDERAZGO", true);
        Competencia comp2 = crearCompetencia(2L, "ARQUITECTURA", true);

        when(puestoRepository.existsByCodigoIgnoreCase("P010")).thenReturn(false);
        when(puestoRepository.existsByNombreIgnoreCaseAndEliminadoFalse("ARQUITECTO DE SOFTWARE")).thenReturn(false);
        when(competenciaRepository.findById(1L)).thenReturn(Optional.of(comp1));
        when(competenciaRepository.findById(2L)).thenReturn(Optional.of(comp2));
        when(puestoRepository.save(any(Puesto.class))).thenAnswer(inv -> {
            Puesto p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        PuestoDTO creado = puestoService.darAlta(entrada);

        assertEquals(10L, creado.getId());
        assertEquals("P010", creado.getCodigo());
        assertEquals("ARQUITECTO DE SOFTWARE", creado.getNombre());
        assertEquals("DISEÑO DE SISTEMAS DISTRIBUIDOS", creado.getDescripcion());
        assertEquals("TECH SOLUTIONS", creado.getEmpresa());

        ArgumentCaptor<Puesto> captor = ArgumentCaptor.forClass(Puesto.class);
        verify(puestoRepository).save(captor.capture());
        Puesto persistido = captor.getValue();
        assertFalse(persistido.isEliminado());
        assertEquals(2, persistido.getCompetenciasPuesto().size());
        assertEquals(9, persistido.getCompetenciasPuesto().get(0).getPonderacion());
        assertEquals(7, persistido.getCompetenciasPuesto().get(1).getPonderacion());
    }

    @Test
    @DisplayName("CU009: Lanza SolicitudInvalidaException si el DTO recibido es null")
    void darAlta_dtoNulo_lanzaExcepcion() {
        assertThrows(SolicitudInvalidaException.class, () -> puestoService.darAlta(null));
        verifyNoInteractions(puestoRepository, competenciaRepository);
    }

    @Test
    @DisplayName("CU009 (Flujo 2.A): Acumula todas las omisiones, competencias repetidas y ponderaciones fuera de rango")
    void darAlta_camposFaltantesYReglasInvalidas_acumulaTodosLosErroresYNoGuarda() {
        PuestoDTO invalido = PuestoDTO.builder()
                .codigo("   ")
                .nombre("")
                .descripcion(null)
                .empresa("")
                .competencias(List.of(
                        PuestoDTO.CompetenciaPuestoDTO.builder().competenciaId(1L).ponderacion(-1).build(),
                        PuestoDTO.CompetenciaPuestoDTO.builder().competenciaId(1L).ponderacion(11).build()
                ))
                .build();

        SolicitudInvalidaException ex = assertThrows(
                SolicitudInvalidaException.class,
                () -> puestoService.darAlta(invalido));

        assertEquals(7, ex.getDetalles().size());
        verify(puestoRepository, never()).save(any());
    }

    @Test
    @DisplayName("CU009 (Flujo 2.B): Lanza ConflictoException si el código y/o nombre ya existen")
    void darAlta_codigoYNombreDuplicados_lanzaConflicto() {
        PuestoDTO duplicado = PuestoDTO.builder()
                .codigo("p001")
                .nombre("desarrollador java senior")
                .descripcion("DESC")
                .empresa("TECH SOLUTIONS")
                .competencias(List.of(
                        PuestoDTO.CompetenciaPuestoDTO.builder().competenciaId(1L).ponderacion(8).build()
                ))
                .build();

        when(puestoRepository.existsByCodigoIgnoreCase("P001")).thenReturn(true);
        when(puestoRepository.existsByNombreIgnoreCaseAndEliminadoFalse("DESARROLLADOR JAVA SENIOR"))
                .thenReturn(true);

        ConflictoException ex = assertThrows(
                ConflictoException.class,
                () -> puestoService.darAlta(duplicado));

        assertEquals(2, ex.getDetalles().size());
        verify(puestoRepository, never()).save(any());
    }

    @Test
    @DisplayName("CU009: Lanza RecursoNoEncontradoException si alguna competencia no existe o está inactiva")
    void darAlta_competenciaInactivaOInexistente_lanzaRecursoNoEncontrado() {
        PuestoDTO dto = PuestoDTO.builder()
                .codigo("P099")
                .nombre("ANALISTA QA")
                .descripcion("PRUEBAS AUTOMATIZADAS")
                .empresa("TECH SOLUTIONS")
                .competencias(List.of(
                        PuestoDTO.CompetenciaPuestoDTO.builder().competenciaId(99L).ponderacion(7).build()
                ))
                .build();

        Competencia inactiva = crearCompetencia(99L, "OBSOLETA", false);

        when(puestoRepository.existsByCodigoIgnoreCase("P099")).thenReturn(false);
        when(puestoRepository.existsByNombreIgnoreCaseAndEliminadoFalse("ANALISTA QA")).thenReturn(false);
        when(competenciaRepository.findById(99L)).thenReturn(Optional.of(inactiva));

        assertThrows(RecursoNoEncontradoException.class, () -> puestoService.darAlta(dto));
        verify(puestoRepository, never()).save(any());
    }

    // =========================================================================
    // 3. CU011 - DAR DE BAJA PUESTO O FUNCIÓN
    // =========================================================================

    @Test
    @DisplayName("CU011: Realiza la baja lógica del puesto y guarda el registro de auditoría")
    void darBaja_puestoSinEvaluaciones_marcaEliminadoYRegistraAuditoria() {
        Puesto puesto = Puesto.builder()
                .id(1L)
                .codigo("P001")
                .nombre("DESARROLLADOR JAVA SENIOR")
                .empresa("TECH SOLUTIONS")
                .eliminado(false)
                .build();

        when(puestoRepository.findByIdAndEliminadoFalse(1L)).thenReturn(Optional.of(puesto));
        when(evaluacionRepository.existsByPuestoId(1L)).thenReturn(false);

        puestoService.darBaja(1L, "admin_consultor");

        assertTrue(puesto.isEliminado());
        verify(puestoRepository).save(puesto);

        ArgumentCaptor<RegistroAuditoria> auditoriaCaptor = ArgumentCaptor.forClass(RegistroAuditoria.class);
        verify(registroAuditoriaRepository).save(auditoriaCaptor.capture());
        RegistroAuditoria registro = auditoriaCaptor.getValue();
        assertEquals("BAJA_LOGICA", registro.getAccion());
        assertEquals("PUESTO", registro.getEntidad());
        assertEquals(1L, registro.getEntidadId());
        assertEquals("P001 - DESARROLLADOR JAVA SENIOR", registro.getDetalle());
        assertEquals("admin_consultor", registro.getUsuario());
        assertNotNull(registro.getFechaHora());
    }

    @Test
    @DisplayName("CU011 (Flujo 2.A): Lanza ConflictoException y no elimina si el puesto tiene evaluaciones")
    void darBaja_puestoEnUso_lanzaConflictoYNoElimina() {
        Puesto puesto = Puesto.builder()
                .id(1L)
                .codigo("P001")
                .nombre("DESARROLLADOR JAVA SENIOR")
                .eliminado(false)
                .build();

        when(puestoRepository.findByIdAndEliminadoFalse(1L)).thenReturn(Optional.of(puesto));
        when(evaluacionRepository.existsByPuestoId(1L)).thenReturn(true);

        ConflictoException ex = assertThrows(
                ConflictoException.class,
                () -> puestoService.darBaja(1L, "admin_consultor"));

        assertEquals(
                "El puesto DESARROLLADOR JAVA SENIOR está siendo usado en la base de datos y no puede eliminarse",
                ex.getMessage());
        assertFalse(puesto.isEliminado());
        verify(puestoRepository, never()).save(any());
        verifyNoInteractions(registroAuditoriaRepository);
    }

    @Test
    @DisplayName("CU011: Lanza RecursoNoEncontradoException si el puesto no existe o ya fue eliminado")
    void darBaja_puestoInexistente_lanzaRecursoNoEncontrado() {
        when(puestoRepository.findByIdAndEliminadoFalse(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> puestoService.darBaja(99L, "admin"));
        verifyNoInteractions(evaluacionRepository, registroAuditoriaRepository);
    }

    // =========================================================================
    // 4. CU025 - COMPETENCIAS EVALUABLES DEL PUESTO
    // =========================================================================

    @Test
    @DisplayName("CU025: Identifica qué competencias requeridas son evaluables y cuáles no")
    void obtenerCompetenciasConFactores_distingueEvaluablesYNoEvaluables() {
        Puesto puesto = Puesto.builder()
                .id(1L)
                .codigo("P001")
                .nombre("DESARROLLADOR JAVA SENIOR")
                .empresa("TECH SOLUTIONS")
                .build();

        Competencia c1 = crearCompetencia(10L, "JAVA", true);
        Competencia c2 = crearCompetencia(20L, "INGLÉS", true);

        List<PuestoCompetencia> requeridas = List.of(
                PuestoCompetencia.builder().puesto(puesto).competencia(c1).ponderacion(8).build(),
                PuestoCompetencia.builder().puesto(puesto).competencia(c2).ponderacion(5).build()
        );

        when(puestoRepository.findByIdAndEliminadoFalse(1L)).thenReturn(Optional.of(puesto));
        when(puestoCompetenciaRepository.buscarPorPuesto(1L)).thenReturn(requeridas);
        when(parametros.getCantidadPreguntasPorFactor()).thenReturn(2);
        when(preguntaRepository.competenciasConFactoresEvaluables(List.of(10L, 20L), 2))
                .thenReturn(List.of(10L));

        PuestoCompetenciasDTO dto = puestoService.obtenerCompetenciasConFactores(1L);

        assertEquals(1L, dto.getPuestoId());
        assertFalse(dto.isEvaluable());
        assertEquals(List.of("INGLÉS"), dto.getCompetenciasNoEvaluables());
        assertTrue(dto.getCompetencias().get(0).isEvaluable());
        assertFalse(dto.getCompetencias().get(1).isEvaluable());
    }

    private Competencia crearCompetencia(Long id, String nombre, Boolean activa) {
        Competencia competencia = new Competencia();
        competencia.setId(id);
        competencia.setNombre(nombre);
        competencia.setActiva(activa);
        return competencia;
    }
}