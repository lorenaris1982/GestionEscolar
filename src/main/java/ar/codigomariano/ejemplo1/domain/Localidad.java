
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table( name = "localidad")
    
    

public class Localidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(name = "codigo_georef", unique = true, length = 20)
    private String codigoGeoref;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provincia_id", nullable = false)
    private Provincia provincia;

    @Column(nullable = false)
    private boolean activa = true;

    protected Localidad() {
    }

    // Constructor existente.
    public Localidad(String nombre, Provincia provincia) {
        this.nombre = nombre;
        this.provincia = provincia;
    }

    // Constructor para importar localidades desde Georef.
    public Localidad(
            String nombre,
            Provincia provincia,
            String codigoGeoref) {

        this.nombre = nombre;
        this.provincia = provincia;
        this.codigoGeoref = codigoGeoref;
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

    public String getCodigoGeoref() {
        return codigoGeoref;
    }

    public void setCodigoGeoref(String codigoGeoref) {
        this.codigoGeoref = codigoGeoref;
    }

    public Provincia getProvincia() {
        return provincia;
    }

    public void setProvincia(Provincia provincia) {
        this.provincia = provincia;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}


