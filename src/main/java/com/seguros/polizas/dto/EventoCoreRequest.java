package com.seguros.polizas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Contrato del servicio agnóstico de edición (capa media WebLogic). */
public record EventoCoreRequest(
        @NotBlank String evento,
        @NotNull Long polizaId) {
}
