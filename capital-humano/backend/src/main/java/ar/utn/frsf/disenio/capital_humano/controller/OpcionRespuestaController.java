package ar.utn.frsf.disenio.capital_humano.controller;

import ar.utn.frsf.disenio.capital_humano.dto.OpcionRespuestaDTO;
import ar.utn.frsf.disenio.capital_humano.service.OpcionRespuestaService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/opciones-respuesta")
public class OpcionRespuestaController {

    private final OpcionRespuestaService opcionRespuestaService;

    public OpcionRespuestaController(OpcionRespuestaService opcionRespuestaService) {
        this.opcionRespuestaService = opcionRespuestaService;
    }

    // Endpoint existente (conservado para compatibilidad con CU021)
    @GetMapping("/activas")
    public List<OpcionRespuestaDTO> listarActivas() {
        return opcionRespuestaService.listarActivas();
    }

    // CU024: Listar / buscar opciones de respuesta por nombre
    @GetMapping
    public ResponseEntity<List<OpcionRespuestaDTO>> listar(
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(opcionRespuestaService.buscar(nombre));
    }

    // CU029: Dar de alta Opción de Respuesta
    @PostMapping
    public ResponseEntity<OpcionRespuestaDTO> darAlta(
            @RequestBody OpcionRespuestaDTO dto) {
        OpcionRespuestaDTO creada = opcionRespuestaService.darAlta(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }
}
