
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "unidad_academica")
public class UnidadAcademica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 50)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_unidad", nullable = false, length = 30)
    private TipoUnidadAcademica tipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institucion_id", nullable = false)
    private Institucion institucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_padre_id")
    private UnidadAcademica unidadPadre;

    @Column(nullable = false)
    private boolean activa = true;

    protected UnidadAcademica() {
    }

    public UnidadAcademica(
            String nombre,
            String codigo,
            TipoUnidadAcademica tipo,
            Institucion institucion,
            UnidadAcademica unidadPadre) {

        setNombre(nombre);
        setCodigo(codigo);
        setTipo(tipo);
        setInstitucion(institucion);
        setUnidadPadre(unidadPadre);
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
                    "El nombre de la unidad académica es obligatorio."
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

    public TipoUnidadAcademica getTipo() {
        return tipo;
    }

    public void setTipo(TipoUnidadAcademica tipo) {

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "El tipo de unidad académica es obligatorio."
            );
        }

        this.tipo = tipo;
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

        if (unidadPadre != null
                && unidadPadre.getInstitucion() != null
                && !mismaInstitucion(
                        institucion,
                        unidadPadre.getInstitucion())) {

            throw new IllegalArgumentException(
                    "La unidad padre debe pertenecer a la misma institución."
            );
        }

        this.institucion = institucion;
    }

    public UnidadAcademica getUnidadPadre() {
        return unidadPadre;
    }

    public void setUnidadPadre(UnidadAcademica unidadPadre) {

        if (unidadPadre != null) {

            if (unidadPadre == this) {
                throw new IllegalArgumentException(
                        "Una unidad académica no puede ser su propia unidad padre."
                );
            }

            if (institucion == null) {
                throw new IllegalArgumentException(
                        "Debe asignar una institución antes de establecer la unidad padre."
                );
            }

            if (unidadPadre.getInstitucion() == null
                    || !mismaInstitucion(
                            institucion,
                            unidadPadre.getInstitucion())) {

                throw new IllegalArgumentException(
                        "La unidad padre debe pertenecer a la misma institución."
                );
            }
        }

        this.unidadPadre = unidadPadre;
    }

    private boolean mismaInstitucion(
            Institucion institucionA,
            Institucion institucionB) {

        if (institucionA == institucionB) {
            return true;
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
