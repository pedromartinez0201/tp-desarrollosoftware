package ar.utn.frsf.disenio.capital_humano.controller;

import ar.utn.frsf.disenio.capital_humano.dto.CompetenciaDTO;
import ar.utn.frsf.disenio.capital_humano.dto.FactorDTO;
import ar.utn.frsf.disenio.capital_humano.service.CompetenciaService;
import ar.utn.frsf.disenio.capital_humano.service.FactorService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    /**
     * CU012 - Buscar competencias activas por nombre (o listar todas si no se envía filtro).
     * Sin parámetro 'nombre' sigue alimentando los combos del CU017 y CU021.
     */
    @GetMapping
    public List<CompetenciaDTO> listarOBuscar(@RequestParam(required = false) String nombre) {
        return competenciaService.buscar(nombre);
    }

    /** CU013 - Dar de alta Competencia. */
    @PostMapping
    public ResponseEntity<CompetenciaDTO> darAlta(@RequestBody CompetenciaDTO dto) {
        CompetenciaDTO creada = competenciaService.darAlta(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    /** CU015 - Dar de baja Competencia. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> darBaja(
            @PathVariable Long id,
            @RequestHeader(value = "X-Usuario", required = false) String usuario) {
        competenciaService.darBaja(id, usuario);
        return ResponseEntity.noContent().build();
    }

    /** Factores de una competencia: mecanismo de orden del CU017 y combo de factores del CU021. */
    @GetMapping("/{competenciaId}/factores")
    public List<FactorDTO> buscarFactoresPorCompetencia(@PathVariable Long competenciaId) {
        return factorService.buscarPorCompetencia(competenciaId);
    }
}