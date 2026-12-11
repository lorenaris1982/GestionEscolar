
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(
    name = "carrera",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_carrera_oferta_codigo",
            columnNames = {"oferta_educativa_id", "codigo"}
        )
    }
)
public class Carrera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 50)
    private String codigo;

    @Column(length = 500)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oferta_educativa_id", nullable = false)
    private OfertaEducativa ofertaEducativa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_academica_id")
    private UnidadAcademica unidadAcademica;

    @Column(nullable = false)
    private boolean activa = true;

    protected Carrera() {
    }

    public Carrera(
            String nombre,
            String codigo,
            String descripcion,
            OfertaEducativa ofertaEducativa,
            UnidadAcademica unidadAcademica) {

        setOfertaEducativa(ofertaEducativa);
        setUnidadAcademica(unidadAcademica);
        setNombre(nombre);
        setCodigo(codigo);
        setDescripcion(descripcion);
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
                "El nombre de la carrera es obligatorio."
            );
        }

        if (nombre.trim().length() > 150) {
            throw new IllegalArgumentException(
                "El nombre no puede superar los 150 caracteres."
            );
        }

        this.nombre = nombre.trim();
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {

        if (codigo != null && codigo.trim().length() > 50) {
            throw new IllegalArgumentException(
                "El código no puede superar los 50 caracteres."
            );
        }

        this.codigo = (codigo == null || codigo.isBlank())
                ? null
                : codigo.trim();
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

        this.descripcion = (descripcion == null || descripcion.isBlank())
                ? null
                : descripcion.trim();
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

        NivelEducativo nivel = ofertaEducativa.getNivelEducativo();

        if (nivel != NivelEducativo.TERCIARIO
                && nivel != NivelEducativo.UNIVERSITARIO) {

            throw new IllegalArgumentException(
                "Las carreras solo pueden pertenecer a ofertas terciarias o universitarias."
            );
        }

        if (unidadAcademica != null
                && !mismaInstitucion(
                    ofertaEducativa.getInstitucion(),
                    unidadAcademica.getInstitucion())) {

            throw new IllegalArgumentException(
                "La unidad académica debe pertenecer a la misma institución de la oferta educativa."
            );
        }

        this.ofertaEducativa = ofertaEducativa;
    }

    public UnidadAcademica getUnidadAcademica() {
        return unidadAcademica;
    }

    public void setUnidadAcademica(UnidadAcademica unidadAcademica) {

        if (unidadAcademica != null) {

            if (ofertaEducativa == null) {
                throw new IllegalArgumentException(
                    "Debe asignar una oferta educativa antes de asignar una unidad académica."
                );
            }

            if (unidadAcademica.getInstitucion() == null
                    || !mismaInstitucion(
                        ofertaEducativa.getInstitucion(),
                        unidadAcademica.getInstitucion())) {

                throw new IllegalArgumentException(
                    "La unidad académica debe pertenecer a la misma institución de la carrera."
                );
            }
        }

        this.unidadAcademica = unidadAcademica;
    }

    private boolean mismaInstitucion(
            Institucion institucionA,
            Institucion institucionB) {

        if (institucionA == institucionB) {
            return true;
        }

        if (institucionA == null || institucionB == null) {
            return false;
        }

        if (institucionA.getId() == null
                || institucionB.getId() == null) {
            return false;
        }

        return institucionA.getId().equals(institucionB.getId());
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
