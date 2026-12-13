package ar.utn.frsf.disenio.capital_humano.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ar.utn.frsf.disenio.capital_humano.dto.CompetenciaDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.RecursoNoEncontradoException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.model.Competencia;
import ar.utn.frsf.disenio.capital_humano.model.RegistroAuditoria;
import ar.utn.frsf.disenio.capital_humano.repository.CompetenciaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.FactorRepository;
import ar.utn.frsf.disenio.capital_humano.repository.PuestoCompetenciaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.RegistroAuditoriaRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Tests unitarios de CompetenciaService (CU013 y CU015). */
@ExtendWith(MockitoExtension.class)
class CompetenciaServiceTest {

    @Mock
    private CompetenciaRepository competenciaRepository;

    @Mock
    private FactorRepository factorRepository;

    @Mock
    private PuestoCompetenciaRepository puestoCompetenciaRepository;

    @Mock
    private RegistroAuditoriaRepository registroAuditoriaRepository;

    @InjectMocks
    private CompetenciaService competenciaService;

    @Test
    @DisplayName("listarTodas convierte las competencias activas a DTO")
    void listarTodasDevuelveDTOs() {
        Competencia c = new Competencia("COMP-001", "LEALTAD", "DESC");
        c.setId(1L);
        when(competenciaRepository.findByActivaTrueOrderByNombreAsc()).thenReturn(List.of(c));

        List<CompetenciaDTO> resultado = competenciaService.listarTodas();

        assertThat(resultado).containsExactly(new CompetenciaDTO(1L, "COMP-001", "LEALTAD", "DESC"));
    }

    @Test
    @DisplayName("Paso 3: registra la competencia normalizada (sin espacios y en mayusculas)")
    void darAltaRegistraLaCompetencia() {
        when(competenciaRepository.existsByCodigoIgnoreCaseOrNombreIgnoreCase("COMP-006", "COMUNICACION"))
                .thenReturn(false);
        when(competenciaRepository.save(any(Competencia.class))).thenAnswer(inv -> {
            Competencia c = inv.getArgument(0);
            c.setId(6L);
            return c;
        });

        CompetenciaDTO creada = competenciaService.darAlta(
                new CompetenciaDTO(null, "  comp-006 ", "Comunicacion", "Transmitir ideas"));

        assertThat(creada).isEqualTo(new CompetenciaDTO(6L, "COMP-006", "COMUNICACION", "TRANSMITIR IDEAS"));
        ArgumentCaptor<Competencia> captor = ArgumentCaptor.forClass(Competencia.class);
        verify(competenciaRepository).save(captor.capture());
        assertThat(captor.getValue().getActiva()).isTrue();
    }

    @Test
    @DisplayName("2.A: con todos los campos vacios informa TODAS las omisiones")
    void darAltaSinDatosInformaTodasLasOmisiones() {
        assertThatThrownBy(() -> competenciaService.darAlta(new CompetenciaDTO(null, " ", "", null)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .extracting(e -> ((SolicitudInvalidaException) e).getDetalles())
                .isEqualTo(List.of(
                        "El código es obligatorio",
                        "El nombre es obligatorio",
                        "La descripción es obligatoria"));

        verifyNoInteractions(competenciaRepository);
    }

    @Test
    @DisplayName("2.A: un DTO nulo se trata como si faltaran todos los datos")
    void darAltaConDTONuloInformaOmisiones() {
        assertThatThrownBy(() -> competenciaService.darAlta(null))
                .isInstanceOf(SolicitudInvalidaException.class)
                .extracting(e -> ((SolicitudInvalidaException) e).getDetalles())
                .isEqualTo(List.of(
                        "El código es obligatorio",
                        "El nombre es obligatorio",
                        "La descripción es obligatoria"));
    }

    @Test
    @DisplayName("2.A: informa solo el dato que falta")
    void darAltaInformaSoloLaOmisionReal() {
        assertThatThrownBy(() -> competenciaService.darAlta(new CompetenciaDTO(null, "C1", "NOMBRE", null)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .extracting(e -> ((SolicitudInvalidaException) e).getDetalles())
                .isEqualTo(List.of("La descripción es obligatoria"));
    }

    @Test
    @DisplayName("2.B: si el codigo y/o nombre ya existen no se guarda")
    void darAltaConCodigoONombreExistenteLanzaConflicto() {
        when(competenciaRepository.existsByCodigoIgnoreCaseOrNombreIgnoreCase(anyString(), anyString()))
                .thenReturn(true);

        assertThatThrownBy(() -> competenciaService.darAlta(
                new CompetenciaDTO(null, "COMP-999", "liderazgo", "x")))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("código y/o nombre");

        verify(competenciaRepository, never()).save(any());
    }

    // =========================================================================
    // CU015 - DAR DE BAJA COMPETENCIA
    // =========================================================================

    @Test
    @DisplayName("CU015: realiza la baja lógica de la competencia y guarda el registro de auditoría")
    void darBaja_competenciaSinUso_desactivaYRegistraAuditoria() {
        Competencia competencia = new Competencia("COMP-001", "LEALTAD", "DESC");
        competencia.setId(1L);

        when(competenciaRepository.findByIdAndActivaTrue(1L)).thenReturn(Optional.of(competencia));
        when(factorRepository.existsByCompetenciaIdAndActivoTrue(1L)).thenReturn(false);
        when(puestoCompetenciaRepository.existsByCompetenciaIdAndPuestoEliminadoFalse(1L)).thenReturn(false);

        competenciaService.darBaja(1L, "admin_consultor");

        assertThat(competencia.getActiva()).isFalse();
        verify(competenciaRepository).save(competencia);

        ArgumentCaptor<RegistroAuditoria> auditoriaCaptor = ArgumentCaptor.forClass(RegistroAuditoria.class);
        verify(registroAuditoriaRepository).save(auditoriaCaptor.capture());
        RegistroAuditoria registro = auditoriaCaptor.getValue();
        assertThat(registro.getAccion()).isEqualTo("BAJA_LOGICA");
        assertThat(registro.getEntidad()).isEqualTo("COMPETENCIA");
        assertThat(registro.getEntidadId()).isEqualTo(1L);
        assertThat(registro.getDetalle()).isEqualTo("COMP-001 - LEALTAD");
        assertThat(registro.getUsuario()).isEqualTo("admin_consultor");
        assertThat(registro.getFechaHora()).isNotNull();
    }

    @Test
    @DisplayName("CU015 (Flujo 2.A): lanza ConflictoException si la competencia tiene factores activos asociados")
    void darBaja_conFactoresActivos_lanzaConflicto() {
        Competencia competencia = new Competencia("COMP-001", "LEALTAD", "DESC");
        competencia.setId(1L);

        when(competenciaRepository.findByIdAndActivaTrue(1L)).thenReturn(Optional.of(competencia));
        when(factorRepository.existsByCompetenciaIdAndActivoTrue(1L)).thenReturn(true);

        assertThatThrownBy(() -> competenciaService.darBaja(1L, "admin_consultor"))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("La competencia LEALTAD está siendo usada en la base de datos y no puede eliminarse");

        assertThat(competencia.getActiva()).isTrue();
        verify(competenciaRepository, never()).save(any());
        verifyNoInteractions(registroAuditoriaRepository);
    }

    @Test
    @DisplayName("CU015 (Flujo 2.A): lanza ConflictoException si la competencia está asociada a un puesto activo")
    void darBaja_asociadaAPuesto_lanzaConflicto() {
        Competencia competencia = new Competencia("COMP-001", "LEALTAD", "DESC");
        competencia.setId(1L);

        when(competenciaRepository.findByIdAndActivaTrue(1L)).thenReturn(Optional.of(competencia));
        when(factorRepository.existsByCompetenciaIdAndActivoTrue(1L)).thenReturn(false);
        when(puestoCompetenciaRepository.existsByCompetenciaIdAndPuestoEliminadoFalse(1L)).thenReturn(true);

        assertThatThrownBy(() -> competenciaService.darBaja(1L, "admin_consultor"))
                .isInstanceOf(ConflictoException.class)
                .hasMessage("La competencia LEALTAD está siendo usada en la base de datos y no puede eliminarse");

        assertThat(competencia.getActiva()).isTrue();
        verify(competenciaRepository, never()).save(any());
        verifyNoInteractions(registroAuditoriaRepository);
    }

    @Test
    @DisplayName("CU015: lanza RecursoNoEncontradoException si la competencia no existe o ya fue dada de baja")
    void darBaja_competenciaInexistente_lanzaRecursoNoEncontrado() {
        when(competenciaRepository.findByIdAndActivaTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> competenciaService.darBaja(99L, "admin"))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verifyNoInteractions(factorRepository, puestoCompetenciaRepository, registroAuditoriaRepository);
    }
}