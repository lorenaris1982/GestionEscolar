
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(
    name = "provincia",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"nombre", "pais_id"}
        )
    }
)
public class Provincia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "codigo_georef", unique = true, length = 20)
    private String codigoGeoref;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pais_id", nullable = false)
    private Pais pais;

    @Column(nullable = false)
    private boolean activa = true;

    protected Provincia() {
    }

    // Constructor existente: se conserva para no romper código anterior.
    public Provincia(String nombre, Pais pais) {
        this.nombre = nombre;
        this.pais = pais;
    }

    // Constructor para importar provincias desde Georef.
    public Provincia(String nombre, Pais pais, String codigoGeoref) {
        this.nombre = nombre;
        this.pais = pais;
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

    public Pais getPais() {
        return pais;
    }

    public void setPais(Pais pais) {
        this.pais = pais;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
