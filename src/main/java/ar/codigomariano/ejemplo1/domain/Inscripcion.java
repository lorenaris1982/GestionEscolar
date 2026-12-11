
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "inscripcion")
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "alumno_id", nullable = false)
    private Alumno alumno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oferta_educativa_id", nullable = false)
    private OfertaEducativa ofertaEducativa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_estudio_id")
    private PlanEstudio planEstudio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "periodo_lectivo_id", nullable = false)
    private PeriodoLectivo periodoLectivo;

    @Column(name = "fecha_inscripcion", nullable = false)
    private LocalDate fechaInscripcion;

    @Column(name = "fecha_ingreso")
    private LocalDate fechaIngreso;

    @Column(name = "fecha_egreso")
    private LocalDate fechaEgreso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoInscripcion estado = EstadoInscripcion.PENDIENTE;

    @Column(length = 500)
    private String observaciones;

    protected Inscripcion() {
    }

    public Inscripcion(
            Alumno alumno,
            OfertaEducativa ofertaEducativa,
            PlanEstudio planEstudio,
            PeriodoLectivo periodoLectivo,
            LocalDate fechaInscripcion) {

        setAlumno(alumno);
        setOfertaEducativa(ofertaEducativa);
        setPlanEstudio(planEstudio);
        setPeriodoLectivo(periodoLectivo);
        setFechaInscripcion(fechaInscripcion);
    }

    public Long getId() {
        return id;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public void setAlumno(Alumno alumno) {

        if (alumno == null) {
            throw new IllegalArgumentException(
                "El alumno es obligatorio."
            );
        }

        if (ofertaEducativa != null
                && !mismaInstitucion(
                    alumno.getPerfilUsuario().getInstitucion(),
                    ofertaEducativa.getInstitucion())) {

            throw new IllegalArgumentException(
                "El alumno debe pertenecer a la misma institución de la oferta educativa."
            );
        }

        this.alumno = alumno;
    }

    public OfertaEducativa getOfertaEducativa() {
        return ofertaEducativa;
    }

    public void setOfertaEducativa(OfertaEducativa ofertaEducativa) {

        if (ofertaEducativa == null) {
            throw new IllegalArgumentException(
                "La oferta educativa es obligatoria."
            );
        }

        if (alumno != null
                && !mismaInstitucion(
                    alumno.getPerfilUsuario().getInstitucion(),
                    ofertaEducativa.getInstitucion())) {

            throw new IllegalArgumentException(
                "El alumno debe pertenecer a la misma institución de la oferta educativa."
            );
        }

        if (planEstudio != null
                && !mismaOferta(
                    ofertaEducativa,
                    planEstudio.getOfertaEducativa())) {

            throw new IllegalArgumentException(
                "El plan de estudios debe pertenecer a la misma oferta educativa."
            );
        }

        if (periodoLectivo != null
                && !mismaOferta(
                    ofertaEducativa,
                    periodoLectivo.getOfertaEducativa())) {

            throw new IllegalArgumentException(
                "El período lectivo debe pertenecer a la misma oferta educativa."
            );
        }

        this.ofertaEducativa = ofertaEducativa;
    }

    public PlanEstudio getPlanEstudio() {
        return planEstudio;
    }

    public void setPlanEstudio(PlanEstudio planEstudio) {

        if (planEstudio != null) {

            if (ofertaEducativa == null
                    || !mismaOferta(
                        ofertaEducativa,
                        planEstudio.getOfertaEducativa())) {

                throw new IllegalArgumentException(
                    "El plan de estudios debe pertenecer a la misma oferta educativa de la inscripción."
                );
            }
        }

        this.planEstudio = planEstudio;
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

        if (ofertaEducativa != null
                && !mismaOferta(
                    ofertaEducativa,
                    periodoLectivo.getOfertaEducativa())) {

            throw new IllegalArgumentException(
                "El período lectivo debe pertenecer a la misma oferta educativa de la inscripción."
            );
        }

        this.periodoLectivo = periodoLectivo;
    }

    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {
        if (fechaInscripcion == null) {
            throw new IllegalArgumentException(
                "La fecha de inscripción es obligatoria."
            );
        }
        this.fechaInscripcion = fechaInscripcion;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        if (fechaIngreso != null
                && fechaEgreso != null
                && fechaEgreso.isBefore(fechaIngreso)) {
            throw new IllegalArgumentException(
                "La fecha de ingreso no puede ser posterior al egreso."
            );
        }
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDate getFechaEgreso() {
        return fechaEgreso;
    }

    public void setFechaEgreso(LocalDate fechaEgreso) {
        if (fechaEgreso != null
                && fechaIngreso != null
                && fechaEgreso.isBefore(fechaIngreso)) {
            throw new IllegalArgumentException(
                "La fecha de egreso no puede ser anterior al ingreso."
            );
        }
        this.fechaEgreso = fechaEgreso;
    }

    public EstadoInscripcion getEstado() {
        return estado;
    }

    public void setEstado(EstadoInscripcion estado) {
        if (estado == null) {
            throw new IllegalArgumentException(
                "El estado es obligatorio."
            );
        }
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        if (observaciones != null && observaciones.length() > 500) {
            throw new IllegalArgumentException(
                "Las observaciones no pueden superar los 500 caracteres."
            );
        }
        this.observaciones = observaciones;
    }
    
    private boolean mismaOferta(
            OfertaEducativa ofertaA,
            OfertaEducativa ofertaB) {

        if (ofertaA == ofertaB) {
            return true;
        }

        if (ofertaA == null || ofertaB == null
                || ofertaA.getId() == null
                || ofertaB.getId() == null) {
            return false;
        }

        return ofertaA.getId().equals(ofertaB.getId());
    }

    private boolean mismaInstitucion(
            Institucion institucionA,
            Institucion institucionB) {

        if (institucionA == institucionB) {
            return true;
        }

        if (institucionA == null || institucionB == null
                || institucionA.getId() == null
                || institucionB.getId() == null) {
            return false;
        }

        return institucionA.getId().equals(institucionB.getId());
    }
}
