
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "integracion_grupo_academico")
public class IntegracionGrupoAcademico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscripcion_id", nullable = false)
    private Inscripcion inscripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_academico_id", nullable = false)
    private GrupoAcademico grupoAcademico;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;

    @Column(name = "fecha_egreso")
    private LocalDate fechaEgreso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoIntegracionGrupo estado =
            EstadoIntegracionGrupo.ACTIVA;

    protected IntegracionGrupoAcademico() {
    }

    public IntegracionGrupoAcademico(
            Inscripcion inscripcion,
            GrupoAcademico grupoAcademico,
            LocalDate fechaIngreso) {

        setInscripcion(inscripcion);
        setGrupoAcademico(grupoAcademico);
        setFechaIngreso(fechaIngreso);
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

        if (grupoAcademico != null
                && !mismaOferta(
                    inscripcion.getOfertaEducativa(),
                    grupoAcademico.getOfertaEducativa())) {

            throw new IllegalArgumentException(
                "El grupo académico debe pertenecer a la misma oferta educativa de la inscripción."
            );
        }

        this.inscripcion = inscripcion;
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

        if (inscripcion != null
                && !mismaOferta(
                    inscripcion.getOfertaEducativa(),
                    grupoAcademico.getOfertaEducativa())) {

            throw new IllegalArgumentException(
                "El grupo académico debe pertenecer a la misma oferta educativa de la inscripción."
            );
        }

        this.grupoAcademico = grupoAcademico;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {

        if (fechaIngreso == null) {
            throw new IllegalArgumentException(
                "La fecha de ingreso es obligatoria."
            );
        }

        if (fechaEgreso != null
                && fechaEgreso.isBefore(fechaIngreso)) {

            throw new IllegalArgumentException(
                "La fecha de egreso no puede ser anterior al ingreso."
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

    public EstadoIntegracionGrupo getEstado() {
        return estado;
    }

    public void setEstado(EstadoIntegracionGrupo estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                "El estado de integración es obligatorio."
            );
        }

        this.estado = estado;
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
}
