package ar.utn.frsf.disenio.capital_humano.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ar.utn.frsf.disenio.capital_humano.dto.FactorDTO;
import ar.utn.frsf.disenio.capital_humano.exception.ConflictoException;
import ar.utn.frsf.disenio.capital_humano.exception.RecursoNoEncontradoException;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.model.Competencia;
import ar.utn.frsf.disenio.capital_humano.model.Factor;
import ar.utn.frsf.disenio.capital_humano.repository.CompetenciaRepository;
import ar.utn.frsf.disenio.capital_humano.repository.FactorRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Tests unitarios de FactorService (CU016 y CU017). */
@ExtendWith(MockitoExtension.class)
class FactorServiceTest {

    @Mock
    private FactorRepository factorRepository;

    @Mock
    private CompetenciaRepository competenciaRepository;

    @InjectMocks
    private FactorService factorService;

    private Competencia lealtad;

    @BeforeEach
    void setUp() {
        lealtad = new Competencia("COMP-001", "LEALTAD", "DESC");
        lealtad.setId(1L);
    }

    private FactorDTO dtoValido() {
        return new FactorDTO(null, " fact-008 ", "Discrecion", "Reserva", 1L, 3);
    }

    @Test
    @DisplayName("CU016: buscar normaliza filtros nulos y recorta espacios antes de consultar")
    void buscarNormalizaFiltrosYDevuelveDTOs() {
        Factor f = new Factor("FACT-001", "CREDIBILIDAD", "DESC", 2, lealtad);
        f.setId(2L);
        when(factorRepository.buscarPorFiltros("CRED", "")).thenReturn(List.of(f));

        List<FactorDTO> resultado = factorService.buscar("  CRED  ", null);

        assertThat(resultado).containsExactly(
                new FactorDTO(2L, "FACT-001", "CREDIBILIDAD", "DESC", 1L, "LEALTAD", 2));
    }

    @Test
    @DisplayName("buscarPorCompetencia convierte los factores a DTO")
    void buscarPorCompetenciaDevuelveDTOs() {
        Factor f = new Factor("FACT-001", "CREDIBILIDAD", "DESC", 2, lealtad);
        f.setId(2L);
        when(factorRepository.findByCompetenciaIdOrderByNombreAsc(1L)).thenReturn(List.of(f));

        List<FactorDTO> resultado = factorService.buscarPorCompetencia(1L);

        assertThat(resultado).containsExactly(
                new FactorDTO(2L, "FACT-001", "CREDIBILIDAD", "DESC", 1L, "LEALTAD", 2));
    }

    @Test
    @DisplayName("Paso 3: registra el factor normalizado y asociado a su competencia")
    void darAltaRegistraElFactor() {
        when(factorRepository.existsByCodigoIgnoreCaseOrNombreIgnoreCase("FACT-008", "DISCRECION")).thenReturn(false);
        when(factorRepository.existsByCompetenciaIdAndNroOrden(1L, 3)).thenReturn(false);
        when(competenciaRepository.findById(1L)).thenReturn(Optional.of(lealtad));
        when(factorRepository.save(any(Factor.class))).thenAnswer(inv -> {
            Factor f = inv.getArgument(0);
            f.setId(8L);
            return f;
        });

        FactorDTO creado = factorService.darAlta(dtoValido());

        assertThat(creado).isEqualTo(
                new FactorDTO(8L, "FACT-008", "DISCRECION", "RESERVA", 1L, "LEALTAD", 3));
    }

    @Test
    @DisplayName("2.A: un DTO nulo informa TODAS las omisiones")
    void darAltaConDTONuloInformaTodasLasOmisiones() {
        assertThatThrownBy(() -> factorService.darAlta(null))
                .isInstanceOf(SolicitudInvalidaException.class)
                .extracting(e -> ((SolicitudInvalidaException) e).getDetalles())
                .isEqualTo(List.of(
                        "El código es obligatorio",
                        "El nombre es obligatorio",
                        "La descripción es obligatoria",
                        "La competencia es obligatoria",
                        "El nro de orden es obligatorio"));

        verifyNoInteractions(factorRepository, competenciaRepository);
    }

    @Test
    @DisplayName("2.A: el nro de orden debe ser mayor a 0")
    void darAltaConNroOrdenInvalido() {
        assertThatThrownBy(() -> factorService.darAlta(new FactorDTO(null, "F1", "N", "D", 1L, 0)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .extracting(e -> ((SolicitudInvalidaException) e).getDetalles())
                .isEqualTo(List.of("El nro de orden debe ser mayor a 0"));
    }

    @Test
    @DisplayName("2.B: si el codigo y/o nombre ya existen no se valida el orden ni se guarda")
    void darAltaConCodigoONombreExistenteLanzaConflicto() {
        when(factorRepository.existsByCodigoIgnoreCaseOrNombreIgnoreCase(anyString(), anyString())).thenReturn(true);

        assertThatThrownBy(() -> factorService.darAlta(dtoValido()))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("código y/o nombre");

        verify(factorRepository, never()).existsByCompetenciaIdAndNroOrden(anyLong(), any());
        verify(factorRepository, never()).save(any());
    }

    @Test
    @DisplayName("2.C: si el nro de orden ya existe en la competencia no se guarda")
    void darAltaConNroOrdenExistenteLanzaConflicto() {
        when(factorRepository.existsByCodigoIgnoreCaseOrNombreIgnoreCase(anyString(), anyString())).thenReturn(false);
        when(factorRepository.existsByCompetenciaIdAndNroOrden(1L, 3)).thenReturn(true);

        assertThatThrownBy(() -> factorService.darAlta(dtoValido()))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("nro de orden");

        verify(factorRepository, never()).save(any());
    }

    @Test
    @DisplayName("Si la competencia no existe se lanza RecursoNoEncontradoException")
    void darAltaConCompetenciaInexistente() {
        when(factorRepository.existsByCodigoIgnoreCaseOrNombreIgnoreCase(anyString(), anyString())).thenReturn(false);
        when(factorRepository.existsByCompetenciaIdAndNroOrden(1L, 3)).thenReturn(false);
        when(competenciaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> factorService.darAlta(dtoValido()))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(factorRepository, never()).save(any());
    }

    @Test
    @DisplayName("Una competencia dada de baja (inactiva) se trata como inexistente")
    void darAltaConCompetenciaInactiva() {
        lealtad.setActiva(false);
        when(factorRepository.existsByCodigoIgnoreCaseOrNombreIgnoreCase(anyString(), anyString())).thenReturn(false);
        when(factorRepository.existsByCompetenciaIdAndNroOrden(1L, 3)).thenReturn(false);
        when(competenciaRepository.findById(1L)).thenReturn(Optional.of(lealtad));

        assertThatThrownBy(() -> factorService.darAlta(dtoValido()))
                .isInstanceOf(RecursoNoEncontradoException.class);

        verify(factorRepository, never()).save(any());
    }
}