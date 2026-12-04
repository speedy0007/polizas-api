package com.seguros.polizas.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

/**
 * Body opcional. Si no se envía ipc se usa el configurado en app.negocio.ipc.
 * Se expresa como fracción: 0.0520 = 5.20 %.
 */
public record RenovarRequest(
        @DecimalMin(value = "0.0", message = "ipc no puede ser negativo")
        @DecimalMax(value = "1.0", message = "ipc debe expresarse como fracción (ej. 0.0520)")
        BigDecimal ipc) {
}
