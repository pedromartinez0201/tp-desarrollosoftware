package ar.utn.frsf.disenio.capital_humano.controller;

import ar.utn.frsf.disenio.capital_humano.dto.FactorDTO;
import ar.utn.frsf.disenio.capital_humano.service.FactorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/factores")
public class FactorController {

    private final FactorService factorService;

    public FactorController(FactorService factorService) {
        this.factorService = factorService;
    }

    /**
     * CU017 - Dar de alta Factor (paso 2: el actor presiona "Aceptar").
     * Respuestas: 201 paso 3 (creado) | 400 flujo 2.A (faltan datos) |
     * 409 flujo 2.B (codigo y/o nombre existente) o 2.C (nro de orden existente) | 404 competencia inexistente.
     */
    @PostMapping
    public ResponseEntity<FactorDTO> darAlta(@RequestBody FactorDTO dto) {
        FactorDTO creado = factorService.darAlta(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
}
