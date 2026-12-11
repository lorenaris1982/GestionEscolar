
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(
    name = "grupo_academico",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_grupo_oferta_codigo",
            columnNames = {"oferta_educativa_id", "codigo"}
        )
    }
)
public class GrupoAcademico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 50)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_grupo", nullable = false, length = 30)
    private TipoGrupoAcademico tipo;

    @Column(length = 30)
    private String turno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oferta_educativa_id", nullable = false)
    private OfertaEducativa ofertaEducativa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sede_id")
    private Sede sede;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_padre_id")
    private GrupoAcademico grupoPadre;

    @Column(nullable = false)
    private boolean activo = true;

    protected GrupoAcademico() {
    }

    public GrupoAcademico(
            String nombre,
            String codigo,
            TipoGrupoAcademico tipo,
            String turno,
            OfertaEducativa ofertaEducativa,
            Sede sede,
            GrupoAcademico grupoPadre) {

        setOfertaEducativa(ofertaEducativa);
        setSede(sede);
        setGrupoPadre(grupoPadre);
        setNombre(nombre);
        setCodigo(codigo);
        setTipo(tipo);
        setTurno(turno);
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
                "El nombre del grupo académico es obligatorio."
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

    public TipoGrupoAcademico getTipo() {
        return tipo;
    }

    public void setTipo(TipoGrupoAcademico tipo) {

        if (tipo == null) {
            throw new IllegalArgumentException(
                "El tipo de grupo académico es obligatorio."
            );
        }

        this.tipo = tipo;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {

        if (turno != null && turno.trim().length() > 30) {
            throw new IllegalArgumentException(
                "El turno no puede superar los 30 caracteres."
            );
        }

        this.turno = (turno == null || turno.isBlank())
                ? null
                : turno.trim();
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

        if (sede != null) {

            if (!mismaInstitucion(
                    ofertaEducativa.getInstitucion(),
                    sede.getInstitucion())) {

                throw new IllegalArgumentException(
                    "La sede debe pertenecer a la misma institución de la oferta."
                );
            }

            if (ofertaEducativa.getSede() != null
                    && !mismaSede(
                        ofertaEducativa.getSede(),
                        sede)) {

                throw new IllegalArgumentException(
                    "El grupo debe pertenecer a la sede asociada a la oferta educativa."
                );
            }
        }

        if (grupoPadre != null
                && grupoPadre.getOfertaEducativa() != null
                && !mismaOferta(
                    ofertaEducativa,
                    grupoPadre.getOfertaEducativa())) {

            throw new IllegalArgumentException(
                "El grupo padre debe pertenecer a la misma oferta educativa."
            );
        }

        this.ofertaEducativa = ofertaEducativa;
    }

    public Sede getSede() {
        return sede;
    }

    public void setSede(Sede sede) {

        if (sede != null) {

            if (ofertaEducativa == null) {
                throw new IllegalArgumentException(
                    "Debe asignar una oferta antes de asignar una sede."
                );
            }

            if (sede.getInstitucion() == null
                    || !mismaInstitucion(
                        ofertaEducativa.getInstitucion(),
                        sede.getInstitucion())) {

                throw new IllegalArgumentException(
                    "La sede debe pertenecer a la institución de la oferta."
                );
            }

            if (ofertaEducativa.getSede() != null
                    && !mismaSede(
                        ofertaEducativa.getSede(),
                        sede)) {

                throw new IllegalArgumentException(
                    "El grupo debe pertenecer a la sede asociada a la oferta educativa."
                );
            }

            if (grupoPadre != null
                    && grupoPadre.getSede() != null
                    && !mismaSede(grupoPadre.getSede(), sede)) {

                throw new IllegalArgumentException(
                    "El grupo debe pertenecer a la misma sede que su grupo padre."
                );
            }
        }

        this.sede = sede;
    }

    public GrupoAcademico getGrupoPadre() {
        return grupoPadre;
    }

    public void setGrupoPadre(GrupoAcademico grupoPadre) {

        if (grupoPadre != null) {

            if (grupoPadre == this) {
                throw new IllegalArgumentException(
                    "Un grupo no puede ser su propio padre."
                );
            }

            if (ofertaEducativa == null
                    || grupoPadre.getOfertaEducativa() == null
                    || !mismaOferta(
                        ofertaEducativa,
                        grupoPadre.getOfertaEducativa())) {

                throw new IllegalArgumentException(
                    "El grupo padre debe pertenecer a la misma oferta educativa."
                );
            }
        }

        this.grupoPadre = grupoPadre;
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
    
    private boolean mismaSede(Sede sedeA, Sede sedeB) {

        if (sedeA == sedeB) {
            return true;
        }

        if (sedeA == null || sedeB == null
                || sedeA.getId() == null
                || sedeB.getId() == null) {
            return false;
        }

        return sedeA.getId().equals(sedeB.getId());
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
