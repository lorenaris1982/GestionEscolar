
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "institucion")
public class Institucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 50)
    private String codigoInstitucional;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoGestionInstitucion tipoGestion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizacion_id", nullable = false)
    private Organizacion organizacion;

    @Column(nullable = false)
    private boolean activa = true;

    protected Institucion() {
    }

    public Institucion(
            String nombre,
            Organizacion organizacion,
            TipoGestionInstitucion tipoGestion) {

        this.nombre = nombre;
        this.organizacion = organizacion;
        this.tipoGestion = tipoGestion;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCodigoInstitucional() {
        return codigoInstitucional;
    }

    public void setCodigoInstitucional(String codigoInstitucional) {
        this.codigoInstitucional = codigoInstitucional;
    }

    public TipoGestionInstitucion getTipoGestion() {
        return tipoGestion;
    }

    public void setTipoGestion(TipoGestionInstitucion tipoGestion) {
        this.tipoGestion = tipoGestion;
    }

    public Organizacion getOrganizacion() {
        return organizacion;
    }

    public void setOrganizacion(Organizacion organizacion) {
        this.organizacion = organizacion;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
