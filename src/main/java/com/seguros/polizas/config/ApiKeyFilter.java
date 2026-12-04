package com.seguros.polizas.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.seguros.polizas.dto.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Seguridad mínima: todas las peticiones deben traer el header x-api-key.
 * Se excluyen health check y consola H2 (solo desarrollo).
 */
@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ApiKeyFilter.class);

    private final AppProperties props;
    private final ObjectMapper mapper;

    public ApiKeyFilter(AppProperties props, ObjectMapper mapper) {
        this.props = props;
        this.mapper = mapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator/health") || path.startsWith("/h2-console");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String recibida = request.getHeader(props.seguridad().header());
        if (recibida == null || !sonIguales(recibida, props.seguridad().apiKey())) {
            log.warn("Acceso rechazado: api key inválida o ausente en {} {}", request.getMethod(), request.getRequestURI());
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            mapper.writeValue(response.getWriter(), ErrorResponse.of(401, "Unauthorized",
                    "Header " + props.seguridad().header() + " ausente o inválido", request.getRequestURI()));
            return;
        }
        chain.doFilter(request, response);
    }

    /** Comparación en tiempo constante para no filtrar información por timing. */
    private boolean sonIguales(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
