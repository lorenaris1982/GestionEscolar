
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "asignacion_cargo")
public class AsignacionCargo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private CargoInstitucional cargo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "identidad_usuario_id", nullable = false)
    private IdentidadUsuario identidadUsuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institucion_id", nullable = false)
    private Institucion institucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sede_id")
    private Sede sede;

    @Column(nullable = false)
    private boolean activo = true;

    protected AsignacionCargo() {
    }

    public AsignacionCargo(
            CargoInstitucional cargo,
            IdentidadUsuario identidadUsuario,
            Institucion institucion,
            Sede sede) {

        if (cargo == null) {
            throw new IllegalArgumentException(
                    "Debe indicar un cargo institucional."
            );
        }

        if (identidadUsuario == null) {
            throw new IllegalArgumentException(
                    "Debe indicar la identidad de la persona."
            );
        }

        if (institucion == null) {
            throw new IllegalArgumentException(
                    "Debe indicar la institución."
            );
        }

        if (sede != null
                && sede.getInstitucion() != null
                && sede.getInstitucion().getId() != null
                && institucion.getId() != null
                && !institucion.getId().equals(
                        sede.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La sede no pertenece a la institución indicada."
            );
        }

        this.cargo = cargo;
        this.identidadUsuario = identidadUsuario;
        this.institucion = institucion;
        this.sede = sede;
    }

    public Long getId() {
        return id;
    }

    public CargoInstitucional getCargo() {
        return cargo;
    }

    public void setCargo(CargoInstitucional cargo) {
        if (cargo == null) {
            throw new IllegalArgumentException(
                    "El cargo no puede ser nulo."
            );
        }
        this.cargo = cargo;
    }

    public IdentidadUsuario getIdentidadUsuario() {
        return identidadUsuario;
    }

    public void setIdentidadUsuario(IdentidadUsuario identidadUsuario) {
        if (identidadUsuario == null) {
            throw new IllegalArgumentException(
                    "La identidad no puede ser nula."
            );
        }
        this.identidadUsuario = identidadUsuario;
    }

    public Institucion getInstitucion() {
        return institucion;
    }

    public void setInstitucion(Institucion institucion) {
        if (institucion == null) {
            throw new IllegalArgumentException(
                    "La institución no puede ser nula."
            );
        }
        this.institucion = institucion;
    }

    public Sede getSede() {
        return sede;
    }

    public void setSede(Sede sede) {
        if (sede != null
                && sede.getInstitucion() != null
                && sede.getInstitucion().getId() != null
                && institucion != null
                && institucion.getId() != null
                && !institucion.getId().equals(
                        sede.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La sede no pertenece a la institución indicada."
            );
        }

        this.sede = sede;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}

