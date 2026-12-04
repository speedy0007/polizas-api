package com.seguros.polizas.integration;

/**
 * Puerto hacia el servicio agnóstico de edición (capa media WebLogic) que mantiene
 * actualizado el CORE de seguros. El dominio depende de esta interfaz, no del transporte.
 */
public interface CoreEdicionPort {

    void notificarActualizacion(Long polizaId, String operacion);
}
