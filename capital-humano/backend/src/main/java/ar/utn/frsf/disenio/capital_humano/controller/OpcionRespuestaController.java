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

/**
 * Controlador REST que expone los endpoints para la gestión y el alta
 * de Opciones de Respuesta (CU 024 y CU 029).
 *
 * @author Daniela Diaz
 * @version 1.0
 */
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

    /**
     * Lista las opciones de respuesta registradas, permitiendo filtrar por nombre.
     *
     * @param nombre filtro opcional por nombre de opción de respuesta.
     * @return respuesta HTTP 200 OK con el listado de opciones de respuesta encontradas.
     */

    @GetMapping
    public ResponseEntity<List<OpcionRespuestaDTO>> listar(
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(opcionRespuestaService.buscar(nombre));
    }

    /**
     * Registra una nueva opción de respuesta en el sistema (CU 029).
     *
     * @param dto datos de la opción de respuesta y sus ítems a registrar.
     * @return respuesta HTTP 201 Created con la opción de respuesta creada.
     */
    @PostMapping
    public ResponseEntity<OpcionRespuestaDTO> darAlta(
            @RequestBody OpcionRespuestaDTO dto) {
        OpcionRespuestaDTO creada = opcionRespuestaService.darAlta(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }
}
