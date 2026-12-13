package ar.utn.frsf.disenio.capital_humano.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import ar.utn.frsf.disenio.capital_humano.dto.EstadisticaImportacionDTO;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.mapper.CandidatoMapper;
import ar.utn.frsf.disenio.capital_humano.model.Candidato;
import ar.utn.frsf.disenio.capital_humano.repository.CandidatoRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class CandidatoServiceTest {

    private static final String CABECERA_VALIDA =
            "Nro candidato;Apellido;Nombre;Nro documento;Tipo documento;"
                    + "Fecha de nacimiento;Género;Nacionalidad;Email;Escolaridad;Eliminado";

    @Mock
    private CandidatoRepository candidatoRepository;

    @Spy
    private CandidatoMapper candidatoMapper = new CandidatoMapper();

    @InjectMocks
    private CandidatoService candidatoService;

    private MockMultipartFile crearCsv(String nombreArchivo, String contenido) {
        return new MockMultipartFile(
                "archivo",
                nombreArchivo,
                "text/csv",
                contenido.getBytes(StandardCharsets.UTF_8));
    }

    // =========================================================================
    // 1. FLUJO PRINCIPAL (4 RAMAS DEL BLOQUE ALT DEL DIAGRAMA DE SECUENCIA)
    // =========================================================================

    @Test
    @DisplayName("Importa correctamente cubriendo alta, actualización, baja lógica e ignorado")
    void importarCandidatos_cuatroRamasDelFlujo_retornaEstadisticasCorrectas() {
        // Given: CSV con 4 registros (uno por cada rama del diagrama de secuencia)
        String csv = String.join("\n",
                CABECERA_VALIDA,
                // Rama 1: No existe en BD + Eliminado=False -> Creado (normaliza espacios y minúsculas)
                "030;  fernandez  ;  sofia belen  ;41234567;dni;1999-03-10;m;argentina;sfernandez@mail.com;universitario;False",
                // Rama 2: Existe en BD + Eliminado=False -> Actualizado
                "010;RODRIGUEZ;CLAUDIO ALEJANDRO;22222222;DNI;1988-04-12;H;ARGENTINA;crodriguez@mail.com;POSGRADO;False",
                // Rama 3: Existe en BD + Eliminado=True -> Baja lógica
                "014;PEREZ;MARTIN;24444444;DNI;1985-02-10;H;ARGENTINA;mperez@mail.com;TERCIARIO COMPLETO;True",
                // Rama 4: No existe en BD + Eliminado=True -> Ignorado
                "098;RAMIREZ;RAMON;19876543;DNI;1980-11-02;H;ARGENTINA;rramirez@mail.com;SECUNDARIO COMPLETO;True"
        );
        MockMultipartFile archivo = crearCsv("candidatos.csv", csv);

        Candidato existenteActualizar = Candidato.builder()
                .id(1L)
                .numeroCandidato("010")
                .apellido("RODRIGUEZ")
                .nombre("CLAUDIO")
                .tipoDocumento("DNI")
                .numeroDocumento("22222222")
                .eliminado(true) // Incluso si estaba dado de baja, al venir Eliminado=False se reactiva
                .build();

        Candidato existenteEliminar = Candidato.builder()
                .id(2L)
                .numeroCandidato("014")
                .apellido("PEREZ")
                .nombre("MARTIN")
                .tipoDocumento("DNI")
                .numeroDocumento("24444444")
                .eliminado(false)
                .build();

        when(candidatoRepository.findByNumeroCandidato("030")).thenReturn(Optional.empty());
        when(candidatoRepository.findByNumeroCandidato("010")).thenReturn(Optional.of(existenteActualizar));
        when(candidatoRepository.findByNumeroCandidato("014")).thenReturn(Optional.of(existenteEliminar));
        when(candidatoRepository.findByNumeroCandidato("098")).thenReturn(Optional.empty());
        when(candidatoRepository.save(any(Candidato.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        EstadisticaImportacionDTO resultado = candidatoService.importarCandidatos(archivo);

        // Then: verifica estadísticas exactas
        assertEquals(1, resultado.getCandidatosCreados());
        assertEquals(1, resultado.getCandidatosActualizados());
        assertEquals(1, resultado.getCandidatosEliminados());

        // Verifica que save se llamó 3 veces (el 4to registro fue ignorado)
        ArgumentCaptor<Candidato> captor = ArgumentCaptor.forClass(Candidato.class);
        verify(candidatoRepository, times(3)).save(captor.capture());

        List<Candidato> guardados = captor.getAllValues();

        // Candidato creado (030)
        Candidato creado = guardados.get(0);
        assertEquals("030", creado.getNumeroCandidato());
        assertEquals("Fernandez", creado.getApellido());
        assertEquals("Sofia Belen", creado.getNombre());
        assertEquals("DNI", creado.getTipoDocumento());
        assertFalse(creado.isEliminado());

        // Candidato actualizado (010)
        Candidato actualizado = guardados.get(1);
        assertEquals("Rodriguez", actualizado.getApellido());
        assertEquals("Claudio Alejandro", actualizado.getNombre());
        assertFalse(actualizado.isEliminado());

        // Candidato eliminado lógicamente (014)
        Candidato eliminado = guardados.get(2);
        assertTrue(eliminado.isEliminado());
    }

    @Test
    @DisplayName("Soporta archivo CSV con BOM UTF-8 de Excel y líneas en blanco intercaladas")
    void importarCandidatos_conBomUtf8YLineasEnBlanco_procesaSinErrores() {
        // Given: cabecera con BOM (\uFEFF) y líneas vacías
        String csvConBom = "\uFEFF" + CABECERA_VALIDA + "\n\n"
                + "031;ALVAREZ;HECTOR;08456123;LE;1954-07-19;H;ARGENTINA;halvarez@mail.com;SECUNDARIO;False\n"
                + "   \n";
        MockMultipartFile archivo = crearCsv("excel_export.csv", csvConBom);

        when(candidatoRepository.findByNumeroCandidato("031")).thenReturn(Optional.empty());
        when(candidatoRepository.save(any(Candidato.class))).thenAnswer(inv -> inv.getArgument(0));

        // When
        EstadisticaImportacionDTO stats = candidatoService.importarCandidatos(archivo);

        // Then
        assertEquals(1, stats.getCandidatosCreados());
        assertEquals(0, stats.getCandidatosActualizados());
        assertEquals(0, stats.getCandidatosEliminados());
        verify(candidatoRepository, times(1)).save(any(Candidato.class));
    }

    // =========================================================================
    // 2. VALIDACIONES DE ARCHIVO Y CABECERA
    // =========================================================================

    @Test
    @DisplayName("Lanza SolicitudInvalidaException si el archivo es null o está vacío")
    void importarCandidatos_archivoNuloOVacio_lanzaExcepcion() {
        MockMultipartFile vacio = new MockMultipartFile("archivo", "vacio.csv", "text/csv", new byte[0]);

        assertThrows(SolicitudInvalidaException.class, () -> candidatoService.importarCandidatos(null));
        assertThrows(SolicitudInvalidaException.class, () -> candidatoService.importarCandidatos(vacio));
        verifyNoInteractions(candidatoRepository);
    }

    @Test
    @DisplayName("Lanza SolicitudInvalidaException si la extensión no es .csv")
    void importarCandidatos_extensionInvalida_lanzaExcepcion() {
        MockMultipartFile xlsx = crearCsv("candidatos.xlsx", CABECERA_VALIDA);

        SolicitudInvalidaException ex = assertThrows(
                SolicitudInvalidaException.class,
                () -> candidatoService.importarCandidatos(xlsx));

        assertTrue(ex.getMessage().toLowerCase().contains(".csv"));
        verifyNoInteractions(candidatoRepository);
    }

    @Test
    @DisplayName("Lanza SolicitudInvalidaException si la cabecera no tiene 11 columnas separadas por ';'")
    void importarCandidatos_cabeceraInvalida_lanzaExcepcion() {
        MockMultipartFile csvComas = crearCsv("mal_separador.csv", "Nro candidato,Apellido,Nombre\n1,A,B");

        assertThrows(SolicitudInvalidaException.class, () -> candidatoService.importarCandidatos(csvComas));
        verifyNoInteractions(candidatoRepository);
    }

    @Test
    @DisplayName("Lanza SolicitudInvalidaException si el CSV solo tiene cabecera y ningún registro")
    void importarCandidatos_sinRegistros_lanzaExcepcion() {
        MockMultipartFile soloCabecera = crearCsv("sin_datos.csv", CABECERA_VALIDA + "\n");

        assertThrows(SolicitudInvalidaException.class, () -> candidatoService.importarCandidatos(soloCabecera));
        verifyNoInteractions(candidatoRepository);
    }

    @Test
    @DisplayName("Lanza SolicitudInvalidaException si ocurre IOException al leer el stream del archivo")
    void importarCandidatos_errorDeLecturaIO_lanzaExcepcion() throws IOException {
        MultipartFile archivoRoto = mock(MultipartFile.class);
        when(archivoRoto.isEmpty()).thenReturn(false);
        when(archivoRoto.getOriginalFilename()).thenReturn("corrupto.csv");
        when(archivoRoto.getInputStream()).thenThrow(new IOException("Fallo de disco"));

        assertThrows(SolicitudInvalidaException.class, () -> candidatoService.importarCandidatos(archivoRoto));
        verifyNoInteractions(candidatoRepository);
    }

    // =========================================================================
    // 3. VALIDACIONES DE FORMATO POR FILA Y ATOMICIDAD
    // =========================================================================

    @Test
    @DisplayName("Rechaza el archivo completo y detalla todos los errores de fila sin guardar nada en BD")
    void importarCandidatos_filasConErroresDeFormato_lanzaExcepcionConDetallesYNoPersiste() {
        // Given: cada fila viola una regla de validación distinta
        String csvConErrores = String.join("\n",
                CABECERA_VALIDA,
                // Fila 2: Nro candidato no numérico
                "ABC;TORRES;LUIS;30111222;DNI;1990-05-10;H;ARGENTINA;ltorres@mail.com;UNIVERSITARIO;False",
                // Fila 3: Apellido obligatorio vacío
                "040;;ANA;31222333;DNI;1992-07-14;M;ARGENTINA;ana@mail.com;UNIVERSITARIO;False",
                // Fila 4: Tipo documento inválido (PAS)
                "041;RUIZ;CARLOS;32333444;PAS;1989-09-20;H;ARGENTINA;cruiz@mail.com;TERCIARIO;False",
                // Fila 5: Fecha de nacimiento con formato inválido (dd/MM/yyyy)
                "042;MENDEZ;LAURA;33444555;DNI;20/09/1994;M;ARGENTINA;lmendez@mail.com;UNIVERSITARIO;False",
                // Fila 6: Género inválido (X)
                "043;SILVA;JORGE;34555666;DNI;1991-03-12;X;ARGENTINA;jsilva@mail.com;SECUNDARIO;False",
                // Fila 7: Eliminado inválido (SI)
                "044;ORTIZ;ELENA;35666777;DNI;1995-11-08;M;ARGENTINA;eortiz@mail.com;UNIVERSITARIO;SI",
                // Fila 8: Cantidad de columnas incorrecta
                "045;GOMEZ;PEDRO"
        );
        MockMultipartFile archivo = crearCsv("errores.csv", csvConErrores);

        // When
        SolicitudInvalidaException ex = assertThrows(
                SolicitudInvalidaException.class,
                () -> candidatoService.importarCandidatos(archivo));

        // Then: acumuló los 7 errores de fila y nunca tocó el repositorio
        assertEquals(7, ex.getDetalles().size());
        assertTrue(ex.getDetalles().get(0).contains("Fila 2"));
        assertTrue(ex.getDetalles().get(1).contains("Fila 3"));
        assertTrue(ex.getDetalles().get(2).contains("Fila 4"));
        assertTrue(ex.getDetalles().get(3).contains("Fila 5"));
        assertTrue(ex.getDetalles().get(4).contains("Fila 6"));
        assertTrue(ex.getDetalles().get(5).contains("Fila 7"));
        assertTrue(ex.getDetalles().get(6).contains("Fila 8"));

        verify(candidatoRepository, never()).save(any());
    }
}