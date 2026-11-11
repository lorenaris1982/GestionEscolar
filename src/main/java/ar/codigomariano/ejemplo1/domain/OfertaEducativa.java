
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(
    name = "oferta_educativa",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"sede_id", "nivel_educativo"}
        )
    }
)
public class OfertaEducativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_educativo", nullable = false)
    private NivelEducativo nivelEducativo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sede_id", nullable = false)
    private Sede sede;

    @Column(nullable = false)
    private boolean activa = true;

    protected OfertaEducativa() {
    }

    public OfertaEducativa(NivelEducativo nivelEducativo, Sede sede) {
        this.nivelEducativo = nivelEducativo;
        this.sede = sede;
    }

    public Long getId() {
        return id;
    }

    public NivelEducativo getNivelEducativo() {
        return nivelEducativo;
    }

    public void setNivelEducativo(NivelEducativo nivelEducativo) {
        this.nivelEducativo = nivelEducativo;
    }

    public Sede getSede() {
        return sede;
    }

    public void setSede(Sede sede) {
        this.sede = sede;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}

