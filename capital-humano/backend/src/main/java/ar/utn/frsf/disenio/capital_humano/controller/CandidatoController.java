package ar.utn.frsf.disenio.capital_humano.controller;

import ar.utn.frsf.disenio.capital_humano.dto.EstadisticaImportacionDTO;
import ar.utn.frsf.disenio.capital_humano.service.CandidatoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/candidatos")
@RequiredArgsConstructor
public class CandidatoController {

    private final CandidatoService candidatoService;

    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EstadisticaImportacionDTO> importarCandidatos(
            @RequestPart("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(candidatoService.importarCandidatos(archivo));
    }
}