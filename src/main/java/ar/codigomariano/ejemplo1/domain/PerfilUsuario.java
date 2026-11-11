
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "perfil_usuario")
public class PerfilUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RolUsuario rol;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "identidad_usuario_id", nullable = false)
    private IdentidadUsuario identidadUsuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizacion_id")
    private Organizacion organizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institucion_id")
    private Institucion institucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sede_id")
    private Sede sede;

    @Column(nullable = false)
    private boolean activo = true;

    protected PerfilUsuario() {
    }

    public PerfilUsuario(RolUsuario rol) {
        this.rol = rol;
    }

    public PerfilUsuario(
            RolUsuario rol,
            Organizacion organizacion,
            Institucion institucion,
            Sede sede) {

        this.rol = rol;
        this.organizacion = organizacion;
        this.institucion = institucion;
        this.sede = sede;
    }

    public Long getId() {
        return id;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }

    public IdentidadUsuario getIdentidadUsuario() {
        return identidadUsuario;
    }

    public void setIdentidadUsuario(IdentidadUsuario identidadUsuario) {
        this.identidadUsuario = identidadUsuario;
    }

    public Organizacion getOrganizacion() {
        return organizacion;
    }

    public void setOrganizacion(Organizacion organizacion) {
        this.organizacion = organizacion;
    }

    public Institucion getInstitucion() {
        return institucion;
    }

    public void setInstitucion(Institucion institucion) {
        this.institucion = institucion;
    }

    public Sede getSede() {
        return sede;
    }

    public void setSede(Sede sede) {
        this.sede = sede;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}

