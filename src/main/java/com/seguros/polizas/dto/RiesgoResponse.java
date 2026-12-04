package com.seguros.polizas.dto;

import com.seguros.polizas.domain.EstadoRiesgo;
import com.seguros.polizas.domain.Riesgo;

import java.time.LocalDateTime;

public record RiesgoResponse(
        Long id,
        Long polizaId,
        String direccionInmueble,
        String arrendatario,
        String arrendador,
        EstadoRiesgo estado,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaCancelacion) {

    public static RiesgoResponse de(Riesgo r) {
        return new RiesgoResponse(r.getId(), r.getPoliza().getId(), r.getDireccionInmueble(), r.getArrendatario(),
                r.getArrendador(), r.getEstado(), r.getFechaCreacion(), r.getFechaCancelacion());
    }
}
