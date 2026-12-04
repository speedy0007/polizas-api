package com.seguros.polizas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CrearRiesgoRequest(
        @NotBlank(message = "direccionInmueble es obligatorio") @Size(max = 200) String direccionInmueble,
        @NotBlank(message = "arrendatario es obligatorio") @Size(max = 150) String arrendatario,
        @NotBlank(message = "arrendador es obligatorio") @Size(max = 150) String arrendador) {
}
