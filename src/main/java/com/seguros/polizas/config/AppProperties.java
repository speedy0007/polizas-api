package com.seguros.polizas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Seguridad seguridad, Negocio negocio, Core core) {

    public record Seguridad(String apiKey, String header) { }

    public record Negocio(BigDecimal ipc) { }

    public record Core(String baseUrl, int timeoutMs) { }
}
