package com.seguros.polizas.controller;

import com.seguros.polizas.dto.EventoCoreRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Simula el servicio agnóstico de edición expuesto por la capa media WebLogic.
 * Su único propósito: dejar en logs que la operación se intentó enviar al CORE.
 */
@RestController
@RequestMapping("/core-mock")
public class CoreMockController {

    private static final Logger log = LoggerFactory.getLogger("CORE-MOCK");

    @PostMapping("/evento")
    public ResponseEntity<Map<String, String>> recibir(@Valid @RequestBody EventoCoreRequest evento) {
        log.info(">>> [CORE-MOCK] Evento recibido para enviar al CORE: evento={} polizaId={}",
                evento.evento(), evento.polizaId());
        return ResponseEntity.accepted().body(Map.of("resultado", "REGISTRADO"));
    }
}
