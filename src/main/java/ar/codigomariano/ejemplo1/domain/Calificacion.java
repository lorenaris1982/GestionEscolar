
package ar.codigomariano.ejemplo1.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "calificacion",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_calificacion_evaluacion_cursada",
            columnNames = {"evaluacion_id", "cursada_id"}
        )
    }
)
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluacion_id", nullable = false)
    private Evaluacion evaluacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cursada_id", nullable = false)
    private Cursada cursada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valor_escala_id")
    private ValorEscala valorEscala;

    @Column(name = "nota_numerica", precision = 7, scale = 2)
    private BigDecimal notaNumerica;

    @Column(length = 1000)
    private String observacion;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    protected Calificacion() {
    }

    public Calificacion(
            Evaluacion evaluacion,
            Cursada cursada,
            LocalDateTime fechaRegistro) {

        setEvaluacion(evaluacion);
        setCursada(cursada);
        setFechaRegistro(fechaRegistro);
    }

    public Long getId() {
        return id;
    }

    public Evaluacion getEvaluacion() {
        return evaluacion;
    }

    public void setEvaluacion(Evaluacion evaluacion) {
        if (evaluacion == null) {
            throw new IllegalArgumentException(
                "La evaluación es obligatoria."
            );
        }

        this.evaluacion = evaluacion;
    }

    public Cursada getCursada() {
        return cursada;
    }

    public void setCursada(Cursada cursada) {
        if (cursada == null) {
            throw new IllegalArgumentException(
                "La cursada del alumno es obligatoria."
            );
        }

        this.cursada = cursada;
    }

    public ValorEscala getValorEscala() {
        return valorEscala;
    }

    public void setValorEscala(ValorEscala valorEscala) {
        this.valorEscala = valorEscala;
    }

    public BigDecimal getNotaNumerica() {
        return notaNumerica;
    }

    public void setNotaNumerica(BigDecimal notaNumerica) {
        if (notaNumerica != null
                && notaNumerica.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                "La nota numérica no puede ser negativa."
            );
        }

        this.notaNumerica = notaNumerica;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        if (observacion != null && observacion.length() > 1000) {
            throw new IllegalArgumentException(
                "La observación no puede superar los 1000 caracteres."
            );
        }

        this.observacion = observacion == null
                || observacion.isBlank()
                ? null
                : observacion.trim();
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        if (fechaRegistro == null) {
            throw new IllegalArgumentException(
                "La fecha de registro es obligatoria."
            );
        }

        this.fechaRegistro = fechaRegistro;
    }
}
