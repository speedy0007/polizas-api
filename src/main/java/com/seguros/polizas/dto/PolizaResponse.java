package com.seguros.polizas.dto;

import com.seguros.polizas.domain.EstadoPoliza;
import com.seguros.polizas.domain.Poliza;
import com.seguros.polizas.domain.TipoPoliza;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolizaResponse(
        Long id,
        String numero,
        TipoPoliza tipo,
        EstadoPoliza estado,
        String tomador,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        Integer mesesVigencia,
        BigDecimal valorCanon,
        BigDecimal valorPrima) {

    public static PolizaResponse de(Poliza p) {
        return new PolizaResponse(p.getId(), p.getNumero(), p.getTipo(), p.getEstado(), p.getTomador(),
                p.getFechaInicio(), p.getFechaFin(), p.getMesesVigencia(), p.getValorCanon(), p.getValorPrima());
    }
}
