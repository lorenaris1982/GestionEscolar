
package ar.codigomariano.ejemplo1.domain;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "identidad_usuario")
public class IdentidadUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String dni;

    @Column(nullable = false)
    private String contrasena;

    @OneToMany(
            mappedBy = "identidadUsuario",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<PerfilUsuario> perfiles = new ArrayList<>();

    protected IdentidadUsuario() {
    }

    public IdentidadUsuario(String dni, String contrasena) {
        this.dni = dni;
        this.contrasena = contrasena;
    }

    public Long getId() {
        return id;
    }

    public String getDni() {
        return dni;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public List<PerfilUsuario> getPerfiles() {
        return perfiles;
    }

    public void agregarPerfil(PerfilUsuario perfil) {

        boolean existe = perfiles.stream()
                .anyMatch(p ->
                        p.getRol() == perfil.getRol()
                        && mismoAmbito(p, perfil)
                );

        if (existe) {
            throw new IllegalArgumentException(
                    "La persona ya tiene asignado este perfil en el mismo ámbito."
            );
        }

        perfiles.add(perfil);
        perfil.setIdentidadUsuario(this);
    }

    private boolean mismoAmbito(PerfilUsuario a, PerfilUsuario b) {

        return mismaOrganizacion(a.getOrganizacion(), b.getOrganizacion())
                && mismaInstitucion(a.getInstitucion(), b.getInstitucion())
                && mismaSede(a.getSede(), b.getSede());
    }

    private boolean mismaOrganizacion(Organizacion a, Organizacion b) {

        return a == b
                || (a != null && b != null
                && a.getId() != null
                && a.getId().equals(b.getId()));
    }

    private boolean mismaInstitucion(Institucion a, Institucion b) {

        return a == b
                || (a != null && b != null
                && a.getId() != null
                && a.getId().equals(b.getId()));
    }

    private boolean mismaSede(Sede a, Sede b) {

        return a == b
                || (a != null && b != null
                && a.getId() != null
                && a.getId().equals(b.getId()));
    }

    public void quitarPerfil(PerfilUsuario perfil) {

        perfiles.remove(perfil);
        perfil.setIdentidadUsuario(null);
    }
}
