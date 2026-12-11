
package ar.codigomariano.ejemplo1.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "historial_calificacion")
public class HistorialCalificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "calificacion_id", nullable = false)
    private Calificacion calificacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_usuario_id", nullable = false)
    private PerfilUsuario perfilUsuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cambio", nullable = false, length = 30)
    private TipoCambioCalificacion tipoCambio;

    @Column(name = "nota_anterior", precision = 7, scale = 2)
    private BigDecimal notaAnterior;

    @Column(name = "nota_nueva", precision = 7, scale = 2)
    private BigDecimal notaNueva;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valor_escala_anterior_id")
    private ValorEscala valorEscalaAnterior;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valor_escala_nuevo_id")
    private ValorEscala valorEscalaNuevo;

    @Column(name = "observacion_anterior", length = 1000)
    private String observacionAnterior;

    @Column(name = "observacion_nueva", length = 1000)
    private String observacionNueva;

    @Column(name = "fecha_cambio", nullable = false)
    private LocalDateTime fechaCambio;

    @Column(name = "motivo", nullable = false, length = 500)
    private String motivo;

    protected HistorialCalificacion() {
    }

    public HistorialCalificacion(
            Calificacion calificacion,
            PerfilUsuario perfilUsuario,
            TipoCambioCalificacion tipoCambio,
            LocalDateTime fechaCambio,
            String motivo) {

        setCalificacion(calificacion);
        setPerfilUsuario(perfilUsuario);
        setTipoCambio(tipoCambio);
        setFechaCambio(fechaCambio);
        setMotivo(motivo);
    }

    public Long getId() {
        return id;
    }

    public Calificacion getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(Calificacion calificacion) {
        if (calificacion == null) {
            throw new IllegalArgumentException(
                "La calificación es obligatoria."
            );
        }
        this.calificacion = calificacion;
    }

    public PerfilUsuario getPerfilUsuario() {
        return perfilUsuario;
    }

    public void setPerfilUsuario(PerfilUsuario perfilUsuario) {
        if (perfilUsuario == null) {
            throw new IllegalArgumentException(
                "El perfil responsable del cambio es obligatorio."
            );
        }
        this.perfilUsuario = perfilUsuario;
    }

    public TipoCambioCalificacion getTipoCambio() {
        return tipoCambio;
    }

    public void setTipoCambio(TipoCambioCalificacion tipoCambio) {
        if (tipoCambio == null) {
            throw new IllegalArgumentException(
                "El tipo de cambio es obligatorio."
            );
        }
        this.tipoCambio = tipoCambio;
    }

    public BigDecimal getNotaAnterior() {
        return notaAnterior;
    }

    public void setNotaAnterior(BigDecimal notaAnterior) {
        this.notaAnterior = notaAnterior;
    }

    public BigDecimal getNotaNueva() {
        return notaNueva;
    }

    public void setNotaNueva(BigDecimal notaNueva) {
        this.notaNueva = notaNueva;
    }

    public ValorEscala getValorEscalaAnterior() {
        return valorEscalaAnterior;
    }

    public void setValorEscalaAnterior(
            ValorEscala valorEscalaAnterior) {
        this.valorEscalaAnterior = valorEscalaAnterior;
    }

    public ValorEscala getValorEscalaNuevo() {
        return valorEscalaNuevo;
    }

    public void setValorEscalaNuevo(ValorEscala valorEscalaNuevo) {
        this.valorEscalaNuevo = valorEscalaNuevo;
    }

    public String getObservacionAnterior() {
        return observacionAnterior;
    }

    public void setObservacionAnterior(String observacionAnterior) {
        validarObservacion(observacionAnterior);
        this.observacionAnterior = normalizarObservacion(
            observacionAnterior
        );
    }

    public String getObservacionNueva() {
        return observacionNueva;
    }

    public void setObservacionNueva(String observacionNueva) {
        validarObservacion(observacionNueva);
        this.observacionNueva = normalizarObservacion(
            observacionNueva
        );
    }

    private void validarObservacion(String observacion) {
        if (observacion != null && observacion.length() > 1000) {
            throw new IllegalArgumentException(
                "La observación no puede superar los 1000 caracteres."
            );
        }
    }

    private String normalizarObservacion(String observacion) {
        return observacion == null || observacion.isBlank()
                ? null
                : observacion.trim();
    }

    public LocalDateTime getFechaCambio() {
        return fechaCambio;
    }

    public void setFechaCambio(LocalDateTime fechaCambio) {
        if (fechaCambio == null) {
            throw new IllegalArgumentException(
                "La fecha del cambio es obligatoria."
            );
        }
        this.fechaCambio = fechaCambio;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException(
                "El motivo del cambio es obligatorio."
            );
        }

        if (motivo.trim().length() > 500) {
            throw new IllegalArgumentException(
                "El motivo no puede superar los 500 caracteres."
            );
        }

        this.motivo = motivo.trim();
    }
}
