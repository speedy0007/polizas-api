package com.seguros.polizas;

import com.seguros.polizas.integration.CoreEdicionPort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class PolizaApiIntegrationTest {

    private static final String KEY = "x-api-key";
    private static final String VALOR = "123456";

    @Autowired
    MockMvc mvc;

    @MockBean
    CoreEdicionPort corePort;

    @Test
    void sinApiKeyResponde401() throws Exception {
        mvc.perform(get("/polizas")).andExpect(status().isUnauthorized());
        mvc.perform(get("/polizas").header(KEY, "otra")).andExpect(status().isUnauthorized());
    }

    @Test
    void listaPorTipoYEstado() throws Exception {
        mvc.perform(get("/polizas").param("tipo", "COLECTIVA").param("estado", "ACTIVA").header(KEY, VALOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].numero").value("COL-0001"));
    }

    @Test
    void filtroInvalidoResponde400() throws Exception {
        mvc.perform(get("/polizas").param("tipo", "OTRA").header(KEY, VALOR))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listaRiesgosDePoliza() throws Exception {
        mvc.perform(get("/polizas/2/riesgos").header(KEY, VALOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void polizaInexistenteResponde404() throws Exception {
        mvc.perform(get("/polizas/999/riesgos").header(KEY, VALOR))
                .andExpect(status().isNotFound());
    }

    @Test
    void renovarIncrementaPorIpcYNotificaCore() throws Exception {
        mvc.perform(post("/polizas/1/renovar").header(KEY, VALOR)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"ipc\":0.10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RENOVADA"))
                .andExpect(jsonPath("$.valorCanon").value(1650000.00))
                .andExpect(jsonPath("$.valorPrima").value(19800000.00));

        verify(corePort).notificarActualizacion(eq(1L), eq("RENOVACION"));
    }

    @Test
    void renovarSinBodyUsaIpcConfigurado() throws Exception {
        mvc.perform(post("/polizas/1/renovar").header(KEY, VALOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorCanon").value(1578000.00));
    }

    @Test
    void noRenuevaPolizaCancelada() throws Exception {
        mvc.perform(post("/polizas/3/renovar").header(KEY, VALOR))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensaje", containsString("CANCELADA")));
        verifyNoInteractions(corePort);
    }

    @Test
    void cancelarPolizaCancelaRiesgos() throws Exception {
        mvc.perform(post("/polizas/2/cancelar").header(KEY, VALOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));

        mvc.perform(get("/polizas/2/riesgos").header(KEY, VALOR))
                .andExpect(jsonPath("$[*].estado", everyItem(is("CANCELADO"))));

        verify(corePort).notificarActualizacion(2L, "CANCELACION_POLIZA");
    }

    @Test
    void agregarRiesgoAColectiva() throws Exception {
        mvc.perform(post("/polizas/2/riesgos").header(KEY, VALOR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"direccionInmueble":"Calle 1 # 2-3","arrendatario":"Ana","arrendador":"Luis"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.polizaId").value(2));

        mvc.perform(get("/polizas/2/riesgos").header(KEY, VALOR)).andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void agregarRiesgoAIndividualResponde422() throws Exception {
        mvc.perform(post("/polizas/1/riesgos").header(KEY, VALOR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"direccionInmueble":"Calle 1 # 2-3","arrendatario":"Ana","arrendador":"Luis"}
                                """))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void agregarRiesgoValidaCampos() throws Exception {
        mvc.perform(post("/polizas/2/riesgos").header(KEY, VALOR)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles", hasSize(3)));
    }

    @Test
    void cancelarRiesgo() throws Exception {
        mvc.perform(post("/riesgos/3/cancelar").header(KEY, VALOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));
        verify(corePort).notificarActualizacion(2L, "CANCELACION_RIESGO");

        mvc.perform(post("/riesgos/3/cancelar").header(KEY, VALOR))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void coreMockRegistraEvento() throws Exception {
        mvc.perform(post("/core-mock/evento").header(KEY, VALOR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"evento\":\"ACTUALIZACION\",\"polizaId\":555}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.resultado").value("REGISTRADO"));
    }
}
