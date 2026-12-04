package com.seguros.polizas.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record ErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String error,
        String mensaje,
        String path,
        List<String> detalles) {

    public static ErrorResponse of(int status, String error, String mensaje, String path) {
        return new ErrorResponse(OffsetDateTime.now(), status, error, mensaje, path, List.of());
    }
}
