package com.seguros.polizas.integration;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Notifica al CORE solo DESPUÉS del commit: si la transacción local falla,
 * el CORE nunca recibe un cambio que no existe en nuestra base de datos.
 */
@Component
public class CoreSyncListener {

    private final CoreEdicionPort corePort;

    public CoreSyncListener(CoreEdicionPort corePort) {
        this.corePort = corePort;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOperacion(OperacionPolizaEvent evento) {
        corePort.notificarActualizacion(evento.polizaId(), evento.operacion());
    }
}
