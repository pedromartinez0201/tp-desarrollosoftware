package ar.utn.frsf.disenio.capital_humano.controller;

import ar.utn.frsf.disenio.capital_humano.dto.CompetenciaDTO;
import ar.utn.frsf.disenio.capital_humano.dto.FactorDTO;
import ar.utn.frsf.disenio.capital_humano.service.CompetenciaService;
import ar.utn.frsf.disenio.capital_humano.service.FactorService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/competencias")
public class CompetenciaController {

    private final CompetenciaService competenciaService;
    private final FactorService factorService;

    public CompetenciaController(
            CompetenciaService competenciaService,
            FactorService factorService) {
        this.competenciaService = competenciaService;
        this.factorService = factorService;
    }

    /** Combo de competencias (CU017 paso 1 y CU021). */
    @GetMapping
    public List<CompetenciaDTO> listarTodas() {
        return competenciaService.listarTodas();
    }

    /**
     * CU013 - Dar de alta Competencia (paso 2: el actor presiona "Aceptar").
     * Respuestas: 201 paso 3 (creada) | 400 flujo 2.A (faltan datos) | 409 flujo 2.B (codigo y/o nombre existente).
     */
    @PostMapping
    public ResponseEntity<CompetenciaDTO> darAlta(@RequestBody CompetenciaDTO dto) {
        CompetenciaDTO creada = competenciaService.darAlta(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    /** Factores de una competencia: mecanismo de orden del CU017 y combo de factores del CU021. */
    @GetMapping("/{competenciaId}/factores")
    public List<FactorDTO> buscarFactoresPorCompetencia(@PathVariable Long competenciaId) {
        return factorService.buscarPorCompetencia(competenciaId);
    }
}
