
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "asignacion_docente")
public class AsignacionDocente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profesor_id", nullable = false)
    private Profesor profesor;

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
    private EstadoAsignacionDocente estado =
            EstadoAsignacionDocente.PLANIFICADA;

    protected AsignacionDocente() {
    }

    public AsignacionDocente(
            Profesor profesor,
            MateriaPlanEstudio materiaPlanEstudio,
            GrupoAcademico grupoAcademico,
            PeriodoLectivo periodoLectivo,
            LocalDate fechaInicio) {

        setProfesor(profesor);
        setMateriaPlanEstudio(materiaPlanEstudio);
        setGrupoAcademico(grupoAcademico);
        setPeriodoLectivo(periodoLectivo);
        setFechaInicio(fechaInicio);
    }

    public Long getId() {
        return id;
    }

    public Profesor getProfesor() {
        return profesor;
    }

    public void setProfesor(Profesor profesor) {

        if (profesor == null) {
            throw new IllegalArgumentException(
                "El profesor es obligatorio."
            );
        }

        this.profesor = profesor;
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

    public EstadoAsignacionDocente getEstado() {
        return estado;
    }

    public void setEstado(EstadoAsignacionDocente estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                "El estado de la asignación es obligatorio."
            );
        }

        this.estado = estado;
    }
}
