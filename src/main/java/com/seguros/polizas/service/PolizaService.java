package com.seguros.polizas.service;

import com.seguros.polizas.config.AppProperties;
import com.seguros.polizas.domain.EstadoPoliza;
import com.seguros.polizas.domain.Poliza;
import com.seguros.polizas.domain.Riesgo;
import com.seguros.polizas.domain.TipoPoliza;
import com.seguros.polizas.dto.CrearRiesgoRequest;
import com.seguros.polizas.dto.PolizaResponse;
import com.seguros.polizas.dto.RiesgoResponse;
import com.seguros.polizas.exception.RecursoNoEncontradoException;
import com.seguros.polizas.integration.OperacionPolizaEvent;
import com.seguros.polizas.repository.PolizaRepository;
import com.seguros.polizas.repository.RiesgoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PolizaService {

    private static final Logger log = LoggerFactory.getLogger(PolizaService.class);

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;
    private final ApplicationEventPublisher eventos;
    private final AppProperties props;

    public PolizaService(PolizaRepository polizaRepository, RiesgoRepository riesgoRepository,
                         ApplicationEventPublisher eventos, AppProperties props) {
        this.polizaRepository = polizaRepository;
        this.riesgoRepository = riesgoRepository;
        this.eventos = eventos;
        this.props = props;
    }

    // ------------------------------------------------------------------ consultas

    @Transactional(readOnly = true)
    public List<PolizaResponse> listar(TipoPoliza tipo, EstadoPoliza estado) {
        return polizaRepository.buscar(tipo, estado).stream().map(PolizaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public PolizaResponse obtener(Long id) {
        return PolizaResponse.de(buscarPoliza(id));
    }

    @Transactional(readOnly = true)
    public List<RiesgoResponse> listarRiesgos(Long polizaId) {
        buscarPoliza(polizaId); // 404 si no existe
        return riesgoRepository.findByPolizaIdOrderByIdAsc(polizaId).stream().map(RiesgoResponse::de).toList();
    }

    // ------------------------------------------------------------------ comandos

    @Transactional
    public PolizaResponse renovar(Long id, BigDecimal ipcSolicitado) {
        Poliza poliza = buscarPoliza(id);
        BigDecimal ipc = ipcSolicitado != null ? ipcSolicitado : props.negocio().ipc();
        BigDecimal canonAnterior = poliza.getValorCanon();

        poliza.renovar(ipc);

        log.info("Póliza {} renovada. IPC={} canon {} -> {} prima={}",
                poliza.getNumero(), ipc, canonAnterior, poliza.getValorCanon(), poliza.getValorPrima());
        publicar(poliza.getId(), "RENOVACION");
        return PolizaResponse.de(poliza);
    }

    @Transactional
    public PolizaResponse cancelar(Long id) {
        Poliza poliza = buscarPoliza(id);
        poliza.cancelar();
        log.info("Póliza {} cancelada junto con sus riesgos", poliza.getNumero());
        publicar(poliza.getId(), "CANCELACION_POLIZA");
        return PolizaResponse.de(poliza);
    }

    @Transactional
    public RiesgoResponse agregarRiesgo(Long polizaId, CrearRiesgoRequest req) {
        Poliza poliza = buscarPoliza(polizaId);
        Riesgo riesgo = poliza.agregarRiesgo(req.direccionInmueble(), req.arrendatario(), req.arrendador());
        polizaRepository.saveAndFlush(poliza); // flush para obtener el id generado del riesgo
        log.info("Riesgo {} agregado a póliza {}", riesgo.getId(), poliza.getNumero());
        publicar(poliza.getId(), "ADICION_RIESGO");
        return RiesgoResponse.de(riesgo);
    }

    @Transactional
    public RiesgoResponse cancelarRiesgo(Long riesgoId) {
        Riesgo riesgo = riesgoRepository.findById(riesgoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Riesgo " + riesgoId + " no existe"));
        riesgo.cancelar(LocalDateTime.now());
        log.info("Riesgo {} cancelado (póliza {})", riesgoId, riesgo.getPoliza().getNumero());
        publicar(riesgo.getPoliza().getId(), "CANCELACION_RIESGO");
        return RiesgoResponse.de(riesgo);
    }

    // ------------------------------------------------------------------ helpers

    private Poliza buscarPoliza(Long id) {
        return polizaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Póliza " + id + " no existe"));
    }

    private void publicar(Long polizaId, String operacion) {
        eventos.publishEvent(new OperacionPolizaEvent(polizaId, operacion));
    }
}
