package com.seguros.polizas.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.seguros.polizas.domain.exception.ReglaNegocioException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Raíz del agregado. Concentra las reglas de negocio del enunciado para que no queden
 * dispersas en los servicios: cardinalidad de riesgos por tipo, transiciones de estado,
 * ajuste por IPC y cálculo de prima.
 *
 * <p>Invariante de cálculo: {@code canonMensual} es la suma del canon de los riesgos
 * activos y {@code prima = canonMensual * mesesVigencia}. Se recalcula en toda operación
 * que altere la composición de riesgos o el canon; la cancelación de la póliza es la
 * excepción deliberada, porque conserva los valores históricos con los que se emitió.
 */
@Entity
@Table(name = "poliza")
public class Poliza {

    private static final int ESCALA_MONETARIA = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_poliza", nullable = false, unique = true, length = 30)
    private String numeroPoliza;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPoliza tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPoliza estado;

    @Column(name = "vigencia_inicio", nullable = false)
    private LocalDate vigenciaInicio;

    @Column(name = "vigencia_fin", nullable = false)
    private LocalDate vigenciaFin;

    @Column(name = "meses_vigencia", nullable = false)
    private int mesesVigencia;

    @Column(name = "canon_mensual", nullable = false, precision = 15, scale = 2)
    private BigDecimal canonMensual;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal prima;

    @Column(name = "numero_renovaciones", nullable = false)
    private int numeroRenovaciones;

    @OneToMany(mappedBy = "poliza", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Riesgo> riesgos = new ArrayList<>();

    /** Requerido por JPA. */
    protected Poliza() {
    }

    public Poliza(String numeroPoliza, TipoPoliza tipo, LocalDate vigenciaInicio, int mesesVigencia) {
        this.numeroPoliza = numeroPoliza;
        this.tipo = tipo;
        this.estado = EstadoPoliza.VIGENTE;
        this.vigenciaInicio = vigenciaInicio;
        this.mesesVigencia = mesesVigencia;
        this.vigenciaFin = vigenciaInicio.plusMonths(mesesVigencia);
        this.canonMensual = BigDecimal.ZERO.setScale(ESCALA_MONETARIA);
        this.prima = BigDecimal.ZERO.setScale(ESCALA_MONETARIA);
        this.numeroRenovaciones = 0;
    }

    /**
     * Incorpora un riesgo. Valida que la póliza admita modificaciones y que no supere
     * la cardinalidad de su tipo: una individual solo puede tener un riesgo activo.
     */
    public void agregarRiesgo(Riesgo riesgo) {
        if (estado == EstadoPoliza.CANCELADA) {
            throw new ReglaNegocioException(
                    "No se pueden agregar riesgos a la póliza " + numeroPoliza + " porque está CANCELADA");
        }
        if (contarRiesgosActivos() >= tipo.maxRiesgosActivos()) {
            throw new ReglaNegocioException("La póliza " + numeroPoliza + " es " + tipo
                    + " y admite máximo " + tipo.maxRiesgosActivos() + " riesgo(s) activo(s)");
        }
        riesgo.asociarA(this);
        riesgos.add(riesgo);
        recalcularCanonYPrima();
    }

    /** Cancela un riesgo de esta póliza y reajusta canon y prima con los riesgos que siguen activos. */
    public void cancelarRiesgo(Riesgo riesgo) {
        if (!riesgos.contains(riesgo)) {
            throw new ReglaNegocioException(
                    "El riesgo " + riesgo.getId() + " no pertenece a la póliza " + numeroPoliza);
        }
        riesgo.cancelar();
        recalcularCanonYPrima();
    }

    /** Cancela la póliza y, con ella, todos sus riesgos activos. Conserva canon y prima históricos. */
    public void cancelar() {
        if (estado == EstadoPoliza.CANCELADA) {
            throw new ReglaNegocioException("La póliza " + numeroPoliza + " ya se encuentra CANCELADA");
        }
        riesgos.stream().filter(Riesgo::estaActivo).forEach(Riesgo::cancelar);
        this.estado = EstadoPoliza.CANCELADA;
    }

    /**
     * Renueva por el mismo periodo de vigencia inicial ajustando el canon según el IPC.
     * El ajuste se aplica riesgo por riesgo y el canon de la póliza se recompone como su
     * suma, de modo que la póliza y sus riesgos nunca quedan descuadrados.
     *
     * @param ipc incremento expresado en fracción (0.0532 = 5,32 %)
     */
    public void renovar(BigDecimal ipc) {
        if (estado == EstadoPoliza.CANCELADA) {
            throw new ReglaNegocioException(
                    "No se puede renovar la póliza " + numeroPoliza + " porque está CANCELADA");
        }
        if (contarRiesgosActivos() == 0) {
            throw new ReglaNegocioException(
                    "No se puede renovar la póliza " + numeroPoliza + " porque no tiene riesgos activos");
        }
        riesgos.stream().filter(Riesgo::estaActivo).forEach(riesgo -> riesgo.ajustarCanonPorIpc(ipc));
        this.vigenciaInicio = vigenciaFin;
        this.vigenciaFin = vigenciaInicio.plusMonths(mesesVigencia);
        this.numeroRenovaciones++;
        this.estado = EstadoPoliza.RENOVADA;
        recalcularCanonYPrima();
    }

    private void recalcularCanonYPrima() {
        this.canonMensual = riesgos.stream()
                .filter(Riesgo::estaActivo)
                .map(Riesgo::getCanonMensual)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        this.prima = canonMensual.multiply(BigDecimal.valueOf(mesesVigencia))
                .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
    }

    public long contarRiesgosActivos() {
        return riesgos.stream().filter(Riesgo::estaActivo).count();
    }

    public boolean esColectiva() {
        return tipo == TipoPoliza.COLECTIVA;
    }

    public Long getId() {
        return id;
    }

    public String getNumeroPoliza() {
        return numeroPoliza;
    }

    public TipoPoliza getTipo() {
        return tipo;
    }

    public EstadoPoliza getEstado() {
        return estado;
    }

    public LocalDate getVigenciaInicio() {
        return vigenciaInicio;
    }

    public LocalDate getVigenciaFin() {
        return vigenciaFin;
    }

    public int getMesesVigencia() {
        return mesesVigencia;
    }

    public BigDecimal getCanonMensual() {
        return canonMensual;
    }

    public BigDecimal getPrima() {
        return prima;
    }

    public int getNumeroRenovaciones() {
        return numeroRenovaciones;
    }

    public List<Riesgo> getRiesgos() {
        return Collections.unmodifiableList(riesgos);
    }
}
