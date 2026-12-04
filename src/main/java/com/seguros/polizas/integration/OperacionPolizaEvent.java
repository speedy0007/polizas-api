package com.seguros.polizas.integration;

/** Evento de dominio publicado cuando cambia el estado de una póliza o de sus riesgos. */
public record OperacionPolizaEvent(Long polizaId, String operacion) {
}
