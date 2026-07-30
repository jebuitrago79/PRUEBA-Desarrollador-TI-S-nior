package com.seguros.polizas.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import com.seguros.polizas.domain.exception.ReglaNegocioException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Riesgo: el inmueble arrendado que la póliza ampara. Una póliza individual tiene uno;
 * una colectiva, tantos como inmuebles administre la inmobiliaria.
 *
 * <p>No es raíz de agregado: sus cambios de estado se orquestan desde {@link Poliza},
 * que es quien conoce el impacto sobre el canon y la prima.
 */
@Entity
@Table(name = "riesgo")
public class Riesgo {

    private static final int ESCALA_MONETARIA = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "poliza_id", nullable = false)
    private Poliza poliza;

    @Column(name = "documento_arrendatario", nullable = false, length = 20)
    private String documentoArrendatario;

    @Column(name = "nombre_arrendatario", nullable = false, length = 120)
    private String nombreArrendatario;

    @Column(name = "direccion_inmueble", nullable = false, length = 200)
    private String direccionInmueble;

    @Column(name = "canon_mensual", nullable = false, precision = 15, scale = 2)
    private BigDecimal canonMensual;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoRiesgo estado;

    @Column(name = "fecha_inclusion", nullable = false)
    private LocalDate fechaInclusion;

    @Column(name = "fecha_cancelacion")
    private LocalDate fechaCancelacion;

    /** Requerido por JPA. */
    protected Riesgo() {
    }

    public Riesgo(String documentoArrendatario,
                  String nombreArrendatario,
                  String direccionInmueble,
                  BigDecimal canonMensual) {
        this.documentoArrendatario = documentoArrendatario;
        this.nombreArrendatario = nombreArrendatario;
        this.direccionInmueble = direccionInmueble;
        this.canonMensual = canonMensual.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        this.estado = EstadoRiesgo.ACTIVO;
        this.fechaInclusion = LocalDate.now();
    }

    void cancelar() {
        if (estado == EstadoRiesgo.CANCELADO) {
            throw new ReglaNegocioException("El riesgo " + id + " ya se encuentra CANCELADO");
        }
        this.estado = EstadoRiesgo.CANCELADO;
        this.fechaCancelacion = LocalDate.now();
    }

    void ajustarCanonPorIpc(BigDecimal ipc) {
        this.canonMensual = canonMensual.multiply(BigDecimal.ONE.add(ipc))
                .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
    }

    void asociarA(Poliza poliza) {
        this.poliza = poliza;
    }

    public boolean estaActivo() {
        return estado == EstadoRiesgo.ACTIVO;
    }

    public Long getId() {
        return id;
    }

    public Poliza getPoliza() {
        return poliza;
    }

    public String getDocumentoArrendatario() {
        return documentoArrendatario;
    }

    public String getNombreArrendatario() {
        return nombreArrendatario;
    }

    public String getDireccionInmueble() {
        return direccionInmueble;
    }

    public BigDecimal getCanonMensual() {
        return canonMensual;
    }

    public EstadoRiesgo getEstado() {
        return estado;
    }

    public LocalDate getFechaInclusion() {
        return fechaInclusion;
    }

    public LocalDate getFechaCancelacion() {
        return fechaCancelacion;
    }
}
