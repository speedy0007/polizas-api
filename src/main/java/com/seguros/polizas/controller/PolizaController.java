package com.seguros.polizas.controller;

import com.seguros.polizas.domain.EstadoPoliza;
import com.seguros.polizas.domain.TipoPoliza;
import com.seguros.polizas.dto.CrearRiesgoRequest;
import com.seguros.polizas.dto.PolizaResponse;
import com.seguros.polizas.dto.RenovarRequest;
import com.seguros.polizas.dto.RiesgoResponse;
import com.seguros.polizas.service.PolizaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/polizas")
public class PolizaController {

    private final PolizaService service;

    public PolizaController(PolizaService service) {
        this.service = service;
    }

    /** GET /polizas?tipo=COLECTIVA&estado=ACTIVA  (ambos filtros opcionales) */
    @GetMapping
    public List<PolizaResponse> listar(@RequestParam(required = false) TipoPoliza tipo,
                                       @RequestParam(required = false) EstadoPoliza estado) {
        return service.listar(tipo, estado);
    }

    @GetMapping("/{id}")
    public PolizaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @GetMapping("/{id}/riesgos")
    public List<RiesgoResponse> riesgos(@PathVariable Long id) {
        return service.listarRiesgos(id);
    }

    @PostMapping("/{id}/renovar")
    public PolizaResponse renovar(@PathVariable Long id,
                                  @Valid @RequestBody(required = false) RenovarRequest body) {
        return service.renovar(id, body != null ? body.ipc() : null);
    }

    @PostMapping("/{id}/cancelar")
    public PolizaResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }

    @PostMapping("/{id}/riesgos")
    public ResponseEntity<RiesgoResponse> agregarRiesgo(@PathVariable Long id,
                                                        @Valid @RequestBody CrearRiesgoRequest body) {
        RiesgoResponse creado = service.agregarRiesgo(id, body);
        return ResponseEntity.status(HttpStatus.CREATED)
                .location(URI.create("/riesgos/" + creado.id()))
                .body(creado);
    }
}
