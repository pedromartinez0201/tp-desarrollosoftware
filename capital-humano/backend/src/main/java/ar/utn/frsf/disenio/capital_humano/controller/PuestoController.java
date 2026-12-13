package ar.utn.frsf.disenio.capital_humano.controller;

import ar.utn.frsf.disenio.capital_humano.dto.PuestoCompetenciasDTO;
import ar.utn.frsf.disenio.capital_humano.dto.PuestoDTO;
import ar.utn.frsf.disenio.capital_humano.service.PuestoService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/puestos")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class PuestoController {

    private final PuestoService puestoService;

    /** Sin filtros devuelve todos los puestos (carga automática de los desplegables Puesto - Empresa). */
    @GetMapping
    public ResponseEntity<List<PuestoDTO>> listarPuestos(@RequestParam(required = false) String codigo,
                                                         @RequestParam(required = false) String nombre,
                                                         @RequestParam(required = false) String empresa) {
        return ResponseEntity.ok(puestoService.buscar(codigo, nombre, empresa));
    }

    /** CU009 - Dar de alta Puesto o función. */
    @PostMapping
    public ResponseEntity<PuestoDTO> darAltaPuesto(@RequestBody PuestoDTO dto) {
        PuestoDTO creado = puestoService.darAlta(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    /** CU011 - Dar de baja un Puesto o función. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> darBajaPuesto(
            @PathVariable Long id,
            @RequestHeader(value = "X-Usuario", required = false) String usuario) {
        puestoService.darBaja(id, usuario);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/competencias")
    public ResponseEntity<PuestoCompetenciasDTO> obtenerCompetencias(@PathVariable Long id) {
        return ResponseEntity.ok(puestoService.obtenerCompetenciasConFactores(id));
    }
}