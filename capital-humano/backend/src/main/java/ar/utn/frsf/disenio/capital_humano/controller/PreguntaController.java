package ar.utn.frsf.disenio.capital_humano.controller;

import ar.utn.frsf.disenio.capital_humano.dto.GenerarPreguntaIARequestDTO;
import ar.utn.frsf.disenio.capital_humano.dto.PreguntaDTO;
import ar.utn.frsf.disenio.capital_humano.service.PreguntaService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/preguntas")
public class PreguntaController {

    private final PreguntaService preguntaService;

    public PreguntaController(PreguntaService preguntaService) {
        this.preguntaService = preguntaService;
    }

    // GET /api/preguntas?competencia=lealtad&factor=compro&nombre=logro
    @GetMapping
    public List<PreguntaDTO> buscarPreguntasPorFiltros(
            @RequestParam(required = false) String competencia,
            @RequestParam(required = false) String factor,
            @RequestParam(required = false) String nombre) {
        return preguntaService.buscarPreguntasPorFiltros(competencia, factor, nombre);
    }

    @GetMapping("/{id}")
    public PreguntaDTO obtenerPreguntaPorId(@PathVariable Long id) {
        return preguntaService.obtenerPorId(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> darBajaPregunta(
            @PathVariable Long id,
            @RequestHeader(value = "X-Usuario", required = false) String usuario) {
        preguntaService.darBaja(id, usuario);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<PreguntaDTO> darAltaPregunta(@RequestBody PreguntaDTO dto) {
        PreguntaDTO creada = preguntaService.darAlta(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // CU033 (incluido desde CU021 1.A): devuelve una pregunta sugerida por la IA, sin registrarla
    @PostMapping("/generar-ia")
    public PreguntaDTO generarPreguntaConIA(@RequestBody GenerarPreguntaIARequestDTO dto) {
        return preguntaService.generarPreguntaConIA(dto.competenciaId(), dto.factorId());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PreguntaDTO> modificarPregunta(
            @PathVariable Long id,
            @RequestBody PreguntaDTO dto) {
        PreguntaDTO actualizada = preguntaService.modificar(id, dto);
        return ResponseEntity.ok(actualizada);
    }
}