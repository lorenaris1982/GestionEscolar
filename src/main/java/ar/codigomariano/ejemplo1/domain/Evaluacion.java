
package ar.codigomariano.ejemplo1.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "evaluacion")
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asignacion_docente_id", nullable = false)
    private AsignacionDocente asignacionDocente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escala_calificacion_id", nullable = false)
    private EscalaCalificacion escalaCalificacion;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evaluacion", nullable = false, length = 30)
    private TipoEvaluacion tipoEvaluacion;

    @Column(name = "fecha_evaluacion", nullable = false)
    private LocalDate fechaEvaluacion;

    @Column(name = "puntaje_maximo", precision = 7, scale = 2)
    private BigDecimal puntajeMaximo;

    @Column(name = "ponderacion", precision = 5, scale = 2)
    private BigDecimal ponderacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoEvaluacion estado = EstadoEvaluacion.PLANIFICADA;

    protected Evaluacion() {
    }

    public Evaluacion(
            AsignacionDocente asignacionDocente,
            EscalaCalificacion escalaCalificacion,
            String nombre,
            TipoEvaluacion tipoEvaluacion,
            LocalDate fechaEvaluacion) {

        setAsignacionDocente(asignacionDocente);
        setEscalaCalificacion(escalaCalificacion);
        setNombre(nombre);
        setTipoEvaluacion(tipoEvaluacion);
        setFechaEvaluacion(fechaEvaluacion);
    }

    public Long getId() {
        return id;
    }

    public AsignacionDocente getAsignacionDocente() {
        return asignacionDocente;
    }

    public void setAsignacionDocente(
            AsignacionDocente asignacionDocente) {

        if (asignacionDocente == null) {
            throw new IllegalArgumentException(
                "La asignación docente es obligatoria."
            );
        }

        this.asignacionDocente = asignacionDocente;
    }

    public EscalaCalificacion getEscalaCalificacion() {
        return escalaCalificacion;
    }

    public void setEscalaCalificacion(
            EscalaCalificacion escalaCalificacion) {

        if (escalaCalificacion == null) {
            throw new IllegalArgumentException(
                "La escala de calificación es obligatoria."
            );
        }

        if (!escalaCalificacion.isActiva()) {
            throw new IllegalArgumentException(
                "La escala de calificación debe estar activa."
            );
        }

        this.escalaCalificacion = escalaCalificacion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre de la evaluación es obligatorio."
            );
        }

        if (nombre.trim().length() > 150) {
            throw new IllegalArgumentException(
                "El nombre no puede superar los 150 caracteres."
            );
        }

        this.nombre = nombre.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {

        if (descripcion != null && descripcion.length() > 500) {
            throw new IllegalArgumentException(
                "La descripción no puede superar los 500 caracteres."
            );
        }

        this.descripcion = descripcion == null
                || descripcion.isBlank()
                ? null
                : descripcion.trim();
    }

    public TipoEvaluacion getTipoEvaluacion() {
        return tipoEvaluacion;
    }

    public void setTipoEvaluacion(TipoEvaluacion tipoEvaluacion) {

        if (tipoEvaluacion == null) {
            throw new IllegalArgumentException(
                "El tipo de evaluación es obligatorio."
            );
        }

        this.tipoEvaluacion = tipoEvaluacion;
    }

    public LocalDate getFechaEvaluacion() {
        return fechaEvaluacion;
    }

    public void setFechaEvaluacion(LocalDate fechaEvaluacion) {

        if (fechaEvaluacion == null) {
            throw new IllegalArgumentException(
                "La fecha de evaluación es obligatoria."
            );
        }

        this.fechaEvaluacion = fechaEvaluacion;
    }

    public BigDecimal getPuntajeMaximo() {
        return puntajeMaximo;
    }

    public void setPuntajeMaximo(BigDecimal puntajeMaximo) {

        if (puntajeMaximo != null
                && puntajeMaximo.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "El puntaje máximo debe ser mayor que cero."
            );
        }

        this.puntajeMaximo = puntajeMaximo;
    }

    public BigDecimal getPonderacion() {
        return ponderacion;
    }

    public void setPonderacion(BigDecimal ponderacion) {

        if (ponderacion != null
                && (ponderacion.compareTo(BigDecimal.ZERO) < 0
                || ponderacion.compareTo(new BigDecimal("100")) > 0)) {

            throw new IllegalArgumentException(
                "La ponderación debe estar entre 0 y 100."
            );
        }

        this.ponderacion = ponderacion;
    }

    public EstadoEvaluacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoEvaluacion estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                "El estado de la evaluación es obligatorio."
            );
        }

        this.estado = estado;
    }
}
