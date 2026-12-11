
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "asignacion_preceptor")
public class AsignacionPreceptor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_usuario_id", nullable = false)
    private PerfilUsuario perfilUsuario;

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
    private EstadoAsignacionPreceptor estado =
            EstadoAsignacionPreceptor.PLANIFICADA;

    protected AsignacionPreceptor() {
    }

    public AsignacionPreceptor(
            PerfilUsuario perfilUsuario,
            GrupoAcademico grupoAcademico,
            PeriodoLectivo periodoLectivo,
            LocalDate fechaInicio) {

        setPerfilUsuario(perfilUsuario);
        setGrupoAcademico(grupoAcademico);
        setPeriodoLectivo(periodoLectivo);
        setFechaInicio(fechaInicio);
    }

    public Long getId() {
        return id;
    }

    public PerfilUsuario getPerfilUsuario() {
        return perfilUsuario;
    }

    public void setPerfilUsuario(PerfilUsuario perfilUsuario) {

        if (perfilUsuario == null) {
            throw new IllegalArgumentException(
                "El perfil del preceptor es obligatorio."
            );
        }

        if (perfilUsuario.getRol() != RolUsuario.PRECEPTOR) {
            throw new IllegalArgumentException(
                "El perfil debe tener el rol PRECEPTOR."
            );
        }

        if (perfilUsuario.getInstitucion() == null) {
            throw new IllegalArgumentException(
                "El perfil del preceptor debe pertenecer a una institución."
            );
        }

        if (perfilUsuario.getIdentidadUsuario() == null) {
            throw new IllegalArgumentException(
                "El perfil debe estar vinculado a una identidad."
            );
        }

        this.perfilUsuario = perfilUsuario;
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

    public EstadoAsignacionPreceptor getEstado() {
        return estado;
    }

    public void setEstado(EstadoAsignacionPreceptor estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                "El estado de la asignación es obligatorio."
            );
        }

        this.estado = estado;
    }
}
