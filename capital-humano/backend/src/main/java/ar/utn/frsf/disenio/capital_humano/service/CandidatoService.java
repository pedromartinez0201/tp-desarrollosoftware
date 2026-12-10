package ar.utn.frsf.disenio.capital_humano.service;

import ar.utn.frsf.disenio.capital_humano.dto.EstadisticaImportacionDTO;
import ar.utn.frsf.disenio.capital_humano.dto.ImportarCandidatoDTO;
import ar.utn.frsf.disenio.capital_humano.exception.SolicitudInvalidaException;
import ar.utn.frsf.disenio.capital_humano.mapper.CandidatoMapper;
import ar.utn.frsf.disenio.capital_humano.model.Candidato;
import ar.utn.frsf.disenio.capital_humano.repository.CandidatoRepository;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class CandidatoService {

    private final CandidatoRepository candidatoRepository;
    private final CandidatoMapper candidatoMapper;

    @Transactional
    public EstadisticaImportacionDTO importarCandidatos(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new SolicitudInvalidaException("Debe seleccionar un archivo CSV válido.");
        }

        String nombreArchivo = archivo.getOriginalFilename();
        if (nombreArchivo == null || !nombreArchivo.toLowerCase().endsWith(".csv")) {
            throw new SolicitudInvalidaException("El archivo seleccionado debe tener extensión .csv.");
        }

        List<ImportarCandidatoDTO> registros = leerYParsearCSV(archivo);

        int creados = 0;
        int actualizados = 0;
        int eliminados = 0;

        for (ImportarCandidatoDTO datos : registros) {
            Optional<Candidato> existenteOpt =
                    candidatoRepository.findByNumeroCandidato(datos.getNumeroCandidato());

            if (existenteOpt.isEmpty() && !datos.isEliminado()) {
                Candidato nuevo = candidatoMapper.toEntity(datos);
                candidatoRepository.save(nuevo);
                creados++;
            } else if (existenteOpt.isPresent() && !datos.isEliminado()) {
                Candidato existente = existenteOpt.get();
                candidatoMapper.actualizarEntidad(existente, datos);
                candidatoRepository.save(existente);
                actualizados++;
            } else if (existenteOpt.isPresent() && datos.isEliminado()) {
                Candidato existente = existenteOpt.get();
                existente.setEliminado(true);
                candidatoRepository.save(existente);
                eliminados++;
            }
            // existenteOpt.isEmpty() && datos.isEliminado() -> se ignora el registro
        }

        return EstadisticaImportacionDTO.builder()
                .candidatosCreados(creados)
                .candidatosActualizados(actualizados)
                .candidatosEliminados(eliminados)
                .build();
    }

    private List<ImportarCandidatoDTO> leerYParsearCSV(MultipartFile archivo) {
        List<ImportarCandidatoDTO> lista = new ArrayList<>();
        List<String> errores = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(archivo.getInputStream(), StandardCharsets.UTF_8))) {

            String cabecera = reader.readLine();
            if (cabecera == null || cabecera.isBlank()) {
                throw new SolicitudInvalidaException("El archivo CSV se encuentra vacío.");
            }

            cabecera = cabecera.replace("\uFEFF", "");
            String[] colsCabecera = cabecera.split(";", -1);
            if (colsCabecera.length != 11) {
                throw new SolicitudInvalidaException(
                        "Formato de cabecera inválido: se esperan 11 columnas separadas por punto y coma (;).");
            }

            String linea;
            int nroFila = 1;
            while ((linea = reader.readLine()) != null) {
                nroFila++;
                if (linea.isBlank()) {
                    continue;
                }

                String[] cols = linea.split(";", -1);
                if (cols.length != 11) {
                    errores.add("Fila " + nroFila + ": cantidad de columnas incorrecta (" + cols.length + " de 11).");
                    continue;
                }

                try {
                    lista.add(candidatoMapper.toImportarCandidatoDTO(cols, nroFila));
                } catch (IllegalArgumentException e) {
                    errores.add(e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new SolicitudInvalidaException("No se pudo leer el archivo CSV: " + e.getMessage());
        }

        if (!errores.isEmpty()) {
            throw new SolicitudInvalidaException("El archivo CSV contiene errores de formato.", errores);
        }

        if (lista.isEmpty()) {
            throw new SolicitudInvalidaException("El archivo CSV no contiene registros de candidatos para importar.");
        }

        return lista;
    }
}