package com.seguros.polizas.integration;

import com.seguros.polizas.config.AppProperties;
import com.seguros.polizas.config.TraceIdFilter;
import com.seguros.polizas.dto.EventoCoreRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Adapter HTTP hacia la capa media. En este ejercicio apunta a POST /core-mock/evento.
 * Hace hasta 2 intentos con timeout; si falla, deja traza de error para reproceso
 * (en producción: patrón Outbox + reintentos asíncronos + circuit breaker).
 */
@Component
public class CoreEdicionRestAdapter implements CoreEdicionPort {

    private static final Logger log = LoggerFactory.getLogger(CoreEdicionRestAdapter.class);
    private static final String EVENTO = "ACTUALIZACION";
    private static final int MAX_INTENTOS = 2;

    private final RestClient restClient;
    private final AppProperties props;

    public CoreEdicionRestAdapter(AppProperties props, RestClient.Builder builder) {
        this.props = props;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(props.core().timeoutMs());
        factory.setReadTimeout(props.core().timeoutMs());
        this.restClient = builder
                .baseUrl(props.core().baseUrl())
                .requestFactory(factory)
                .build();
    }

    @Override
    public void notificarActualizacion(Long polizaId, String operacion) {
        EventoCoreRequest body = new EventoCoreRequest(EVENTO, polizaId);
        for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
            try {
                restClient.post()
                        .uri("/core-mock/evento")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(props.seguridad().header(), props.seguridad().apiKey())
                        .headers(h -> {
                            String traceId = MDC.get("traceId");
                            if (traceId != null) {
                                h.set(TraceIdFilter.HEADER, traceId);
                            }
                        })
                        .body(body)
                        .retrieve()
                        .toBodilessEntity();
                log.info("CORE notificado: polizaId={} operacion={} intento={}", polizaId, operacion, intento);
                return;
            } catch (RestClientException e) {
                log.warn("Fallo notificando CORE polizaId={} operacion={} intento={}/{}: {}",
                        polizaId, operacion, intento, MAX_INTENTOS, e.getMessage());
            }
        }
        log.error("PENDIENTE_REPROCESO_CORE polizaId={} operacion={}", polizaId, operacion);
    }
}
