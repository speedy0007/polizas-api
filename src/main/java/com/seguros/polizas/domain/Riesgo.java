package com.seguros.polizas.domain;

import com.seguros.polizas.exception.ReglaNegocioException;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Riesgo asegurado = inmueble arrendado (arrendatario asegurado, arrendador beneficiario). */
@Entity
@Table(name = "riesgos", indexes = @Index(name = "idx_riesgo_poliza", columnList = "poliza_id"))
public class Riesgo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "poliza_id", nullable = false)
    private Poliza poliza;

    @Column(name = "direccion_inmueble", nullable = false, length = 200)
    private String direccionInmueble;

    /** Asegurado */
    @Column(nullable = false, length = 150)
    private String arrendatario;

    /** Beneficiario */
    @Column(nullable = false, length = 150)
    private String arrendador;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoRiesgo estado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_cancelacion")
    private LocalDateTime fechaCancelacion;

    protected Riesgo() {
        // JPA
    }

    Riesgo(Poliza poliza, String direccionInmueble, String arrendatario, String arrendador) {
        this.poliza = poliza;
        this.direccionInmueble = direccionInmueble;
        this.arrendatario = arrendatario;
        this.arrendador = arrendador;
        this.estado = EstadoRiesgo.ACTIVO;
        this.fechaCreacion = LocalDateTime.now();
    }

    public void cancelar(LocalDateTime fecha) {
        if (estado == EstadoRiesgo.CANCELADO) {
            throw new ReglaNegocioException("El riesgo " + id + " ya se encuentra CANCELADO");
        }
        this.estado = EstadoRiesgo.CANCELADO;
        this.fechaCancelacion = fecha;
    }

    public boolean estaActivo() {
        return estado == EstadoRiesgo.ACTIVO;
    }

    public Long getId() { return id; }
    public Poliza getPoliza() { return poliza; }
    public String getDireccionInmueble() { return direccionInmueble; }
    public String getArrendatario() { return arrendatario; }
    public String getArrendador() { return arrendador; }
    public EstadoRiesgo getEstado() { return estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaCancelacion() { return fechaCancelacion; }
}
