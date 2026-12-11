
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "oferta_educativa")
public class OfertaEducativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_educativo", nullable = false)
    private NivelEducativo nivelEducativo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institucion_id", nullable = false)
    private Institucion institucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sede_id")
    private Sede sede;

    @Column(nullable = false)
    private boolean activa = true;

    protected OfertaEducativa() {
    }

    public OfertaEducativa(
            NivelEducativo nivelEducativo,
            Institucion institucion,
            Sede sede) {

        setNivelEducativo(nivelEducativo);
        setInstitucion(institucion);
        setSede(sede);
    }

    public Long getId() {
        return id;
    }

    public NivelEducativo getNivelEducativo() {
        return nivelEducativo;
    }

    public void setNivelEducativo(NivelEducativo nivelEducativo) {

        if (nivelEducativo == null) {
            throw new IllegalArgumentException(
                    "El nivel educativo es obligatorio."
            );
        }

        this.nivelEducativo = nivelEducativo;
    }

    public Institucion getInstitucion() {
        return institucion;
    }

    public void setInstitucion(Institucion institucion) {

        if (institucion == null) {
            throw new IllegalArgumentException(
                    "La institución es obligatoria."
            );
        }

        if (sede != null
                && sede.getInstitucion() != null
                && !institucion.getId().equals(
                        sede.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La sede no pertenece a la institución indicada."
            );
        }

        this.institucion = institucion;
    }

    public Sede getSede() {
        return sede;
    }

    public void setSede(Sede sede) {

        if (sede != null) {

            if (institucion == null) {
                throw new IllegalArgumentException(
                        "Debe indicar una institución antes de asignar una sede."
                );
            }

            if (sede.getInstitucion() == null
                    || !institucion.getId().equals(
                            sede.getInstitucion().getId())) {

                throw new IllegalArgumentException(
                        "La sede no pertenece a la institución indicada."
                );
            }
        }

        this.sede = sede;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}

