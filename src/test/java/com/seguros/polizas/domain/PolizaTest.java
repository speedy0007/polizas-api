package com.seguros.polizas.domain;

import com.seguros.polizas.exception.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PolizaTest {

    private Poliza colectiva() {
        return Poliza.nueva("COL-T", TipoPoliza.COLECTIVA, "Inmobiliaria", LocalDate.of(2026, 1, 1),
                12, new BigDecimal("1000000"));
    }

    private Poliza individual() {
        return Poliza.nueva("IND-T", TipoPoliza.INDIVIDUAL, "Arrendatario", LocalDate.of(2026, 1, 1),
                12, new BigDecimal("1000000"));
    }

    @Test
    void primaEsCanonPorMeses() {
        assertThat(colectiva().getValorPrima()).isEqualByComparingTo("12000000");
    }

    @Test
    void renovarAjustaCanonYPrimaPorIpcYCambiaEstado() {
        Poliza p = colectiva();
        p.renovar(new BigDecimal("0.0520"));

        assertThat(p.getValorCanon()).isEqualByComparingTo("1052000.00");
        assertThat(p.getValorPrima()).isEqualByComparingTo("12624000.00");
        assertThat(p.getEstado()).isEqualTo(EstadoPoliza.RENOVADA);
        assertThat(p.getFechaInicio()).isEqualTo(LocalDate.of(2027, 1, 1));
        assertThat(p.getFechaFin()).isEqualTo(LocalDate.of(2028, 1, 1));
    }

    @Test
    void noSePuedeRenovarPolizaCancelada() {
        Poliza p = colectiva();
        p.cancelar();
        assertThatThrownBy(() -> p.renovar(new BigDecimal("0.05")))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("CANCELADA");
    }

    @Test
    void cancelarPolizaCancelaTodosSusRiesgos() {
        Poliza p = colectiva();
        p.agregarRiesgo("Dir 1", "A", "B");
        p.agregarRiesgo("Dir 2", "C", "D");

        p.cancelar();

        assertThat(p.getEstado()).isEqualTo(EstadoPoliza.CANCELADA);
        assertThat(p.getRiesgos()).allMatch(r -> r.getEstado() == EstadoRiesgo.CANCELADO);
    }

    @Test
    void soloColectivaAdmiteAgregarRiesgos() {
        assertThatThrownBy(() -> individual().agregarRiesgo("Dir", "A", "B"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("COLECTIVAS");
    }

    @Test
    void noSeAgreganRiesgosAPolizaCancelada() {
        Poliza p = colectiva();
        p.cancelar();
        assertThatThrownBy(() -> p.agregarRiesgo("Dir", "A", "B"))
                .isInstanceOf(ReglaNegocioException.class);
    }
}
