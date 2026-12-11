
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(
    name = "cursada",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_cursada_inscripcion_materia_periodo",
            columnNames = {
                "inscripcion_id",
                "materia_plan_estudio_id",
                "periodo_lectivo_id"
            }
        )
    }
)
public class Cursada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscripcion_id", nullable = false)
    private Inscripcion inscripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "materia_plan_estudio_id", nullable = false)
    private MateriaPlanEstudio materiaPlanEstudio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_academico_id", nullable = false)
    private GrupoAcademico grupoAcademico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "periodo_lectivo_id", nullable = false)
    private PeriodoLectivo periodoLectivo;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDate fechaFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoCursada estado = EstadoCursada.PENDIENTE;

    protected Cursada() {
    }

    public Cursada(
            Inscripcion inscripcion,
            MateriaPlanEstudio materiaPlanEstudio,
            GrupoAcademico grupoAcademico,
            PeriodoLectivo periodoLectivo,
            LocalDate fechaInicio) {

        setInscripcion(inscripcion);
        setMateriaPlanEstudio(materiaPlanEstudio);
        setGrupoAcademico(grupoAcademico);
        setPeriodoLectivo(periodoLectivo);
        setFechaInicio(fechaInicio);
    }

    public Long getId() {
        return id;
    }

    public Inscripcion getInscripcion() {
        return inscripcion;
    }

    public void setInscripcion(Inscripcion inscripcion) {
        if (inscripcion == null) {
            throw new IllegalArgumentException(
                "La inscripción es obligatoria."
            );
        }
        this.inscripcion = inscripcion;
    }

    public MateriaPlanEstudio getMateriaPlanEstudio() {
        return materiaPlanEstudio;
    }

    public void setMateriaPlanEstudio(
            MateriaPlanEstudio materiaPlanEstudio) {

        if (materiaPlanEstudio == null) {
            throw new IllegalArgumentException(
                "La materia del plan de estudios es obligatoria."
            );
        }
        this.materiaPlanEstudio = materiaPlanEstudio;
    }

    public GrupoAcademico getGrupoAcademico() {
        return grupoAcademico;
    }

    public void setGrupoAcademico(GrupoAcademico grupoAcademico) {
        if (grupoAcademico == null) {
            throw new IllegalArgumentException(
                "El grupo académico es obligatorio."
            );
        }
        this.grupoAcademico = grupoAcademico;
    }

    public PeriodoLectivo getPeriodoLectivo() {
        return periodoLectivo;
    }

    public void setPeriodoLectivo(PeriodoLectivo periodoLectivo) {
        if (periodoLectivo == null) {
            throw new IllegalArgumentException(
                "El período lectivo es obligatorio."
            );
        }
        this.periodoLectivo = periodoLectivo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        if (fechaInicio == null) {
            throw new IllegalArgumentException(
                "La fecha de inicio es obligatoria."
            );
        }

        if (fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                "La fecha de finalización no puede ser anterior al inicio."
            );
        }

        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        if (fechaFin != null
                && fechaInicio != null
                && fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                "La fecha de finalización no puede ser anterior al inicio."
            );
        }

        this.fechaFin = fechaFin;
    }

    public EstadoCursada getEstado() {
        return estado;
    }

    public void setEstado(EstadoCursada estado) {
        if (estado == null) {
            throw new IllegalArgumentException(
                "El estado de la cursada es obligatorio."
            );
        }

        this.estado = estado;
    }
}
