
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDate;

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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "periodo_lectivo",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_periodo_oferta_nombre",
            columnNames = {"oferta_educativa_id", "nombre"}
        )
    }
)
public class PeriodoLectivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_periodo", nullable = false, length = 30)
    private TipoPeriodoLectivo tipoPeriodo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoPeriodoLectivo estado =
            EstadoPeriodoLectivo.PLANIFICADO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oferta_educativa_id", nullable = false)
    private OfertaEducativa ofertaEducativa;

    protected PeriodoLectivo() {
    }

    public PeriodoLectivo(
            String nombre,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            TipoPeriodoLectivo tipoPeriodo,
            OfertaEducativa ofertaEducativa) {

        setNombre(nombre);
        setFechas(fechaInicio, fechaFin);
        setTipoPeriodo(tipoPeriodo);
        setOfertaEducativa(ofertaEducativa);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del período lectivo es obligatorio."
            );
        }

        if (nombre.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 100 caracteres."
            );
        }

        this.nombre = nombre.trim();
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechas(
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException(
                    "Las fechas de inicio y finalización son obligatorias."
            );
        }

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                    "La fecha de finalización no puede ser anterior a la fecha de inicio."
            );
        }

        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public TipoPeriodoLectivo getTipoPeriodo() {
        return tipoPeriodo;
    }

    public void setTipoPeriodo(TipoPeriodoLectivo tipoPeriodo) {

        if (tipoPeriodo == null) {
            throw new IllegalArgumentException(
                    "El tipo de período lectivo es obligatorio."
            );
        }

        this.tipoPeriodo = tipoPeriodo;
    }

    public EstadoPeriodoLectivo getEstado() {
        return estado;
    }

    public void setEstado(EstadoPeriodoLectivo estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado del período lectivo es obligatorio."
            );
        }

        this.estado = estado;
    }

    public OfertaEducativa getOfertaEducativa() {
        return ofertaEducativa;
    }

    public void setOfertaEducativa(OfertaEducativa ofertaEducativa) {

        if (ofertaEducativa == null) {
            throw new IllegalArgumentException(
                    "El período lectivo debe pertenecer a una oferta educativa."
            );
        }

        this.ofertaEducativa = ofertaEducativa;
    }
}
