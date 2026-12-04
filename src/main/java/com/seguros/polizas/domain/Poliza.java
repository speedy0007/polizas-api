package com.seguros.polizas.domain;

import com.seguros.polizas.exception.ReglaNegocioException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Agregado raíz. Las reglas de negocio viven aquí (modelo de dominio rico),
 * el servicio solo orquesta: buscar, invocar el comportamiento, persistir y publicar eventos.
 */
@Entity
@Table(name = "polizas")
public class Poliza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPoliza tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPoliza estado;

    @Column(nullable = false, length = 150)
    private String tomador;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "meses_vigencia", nullable = false)
    private Integer mesesVigencia;

    @Column(name = "valor_canon", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorCanon;

    @Column(name = "valor_prima", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorPrima;

    /** Bloqueo optimista: evita que dos operaciones concurrentes se pisen. */
    @Version
    private Long version;

    @OneToMany(mappedBy = "poliza", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Riesgo> riesgos = new ArrayList<>();

    protected Poliza() {
        // JPA
    }

    // ------------------------------------------------------------------ reglas de negocio

    /**
     * Renueva por el mismo periodo de vigencia inicial ajustando el canon por IPC.
     * Prima = canon mensual x meses de vigencia.
     */
    public void renovar(BigDecimal ipc) {
        if (estado == EstadoPoliza.CANCELADA) {
            throw new ReglaNegocioException("No se puede renovar la póliza " + numero + " porque está CANCELADA");
        }
        if (ipc == null || ipc.signum() < 0) {
            throw new ReglaNegocioException("El IPC debe ser un valor mayor o igual a 0");
        }
        this.valorCanon = valorCanon.multiply(BigDecimal.ONE.add(ipc)).setScale(2, RoundingMode.HALF_UP);
        this.valorPrima = calcularPrima(valorCanon, mesesVigencia);
        this.fechaInicio = fechaFin;
        this.fechaFin = fechaFin.plusMonths(mesesVigencia);
        this.estado = EstadoPoliza.RENOVADA;
    }

    /** Cancelar la póliza cancela todos sus riesgos activos. */
    public void cancelar() {
        if (estado == EstadoPoliza.CANCELADA) {
            throw new ReglaNegocioException("La póliza " + numero + " ya se encuentra CANCELADA");
        }
        LocalDateTime ahora = LocalDateTime.now();
        riesgos.stream().filter(Riesgo::estaActivo).forEach(r -> r.cancelar(ahora));
        this.estado = EstadoPoliza.CANCELADA;
    }

    /**
     * Agregar riesgo exige validar el tipo de póliza:
     * solo COLECTIVA admite riesgos adicionales; una INDIVIDUAL tiene exactamente uno.
     */
    public Riesgo agregarRiesgo(String direccionInmueble, String arrendatario, String arrendador) {
        if (estado == EstadoPoliza.CANCELADA) {
            throw new ReglaNegocioException("No se pueden agregar riesgos a una póliza CANCELADA");
        }
        if (tipo != TipoPoliza.COLECTIVA) {
            throw new ReglaNegocioException(
                    "Solo se pueden agregar riesgos a pólizas COLECTIVAS. Una póliza INDIVIDUAL solo puede tener 1 riesgo");
        }
        Riesgo riesgo = new Riesgo(this, direccionInmueble, arrendatario, arrendador);
        riesgos.add(riesgo);
        return riesgo;
    }

    public static BigDecimal calcularPrima(BigDecimal canon, int meses) {
        return canon.multiply(BigDecimal.valueOf(meses)).setScale(2, RoundingMode.HALF_UP);
    }

    // ------------------------------------------------------------------ getters

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public TipoPoliza getTipo() { return tipo; }
    public EstadoPoliza getEstado() { return estado; }
    public String getTomador() { return tomador; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public Integer getMesesVigencia() { return mesesVigencia; }
    public BigDecimal getValorCanon() { return valorCanon; }
    public BigDecimal getValorPrima() { return valorPrima; }
    public Long getVersion() { return version; }
    public List<Riesgo> getRiesgos() { return Collections.unmodifiableList(riesgos); }

    // Constructor de conveniencia para pruebas / creación
    public static Poliza nueva(String numero, TipoPoliza tipo, String tomador, LocalDate fechaInicio,
                               int meses, BigDecimal canon) {
        Poliza p = new Poliza();
        p.numero = numero;
        p.tipo = tipo;
        p.estado = EstadoPoliza.ACTIVA;
        p.tomador = tomador;
        p.fechaInicio = fechaInicio;
        p.mesesVigencia = meses;
        p.fechaFin = fechaInicio.plusMonths(meses);
        p.valorCanon = canon.setScale(2, RoundingMode.HALF_UP);
        p.valorPrima = calcularPrima(canon, meses);
        return p;
    }
}
