
package ar.codigomariano.ejemplo1.domain;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "identidad_usuario")
public class IdentidadUsuario extends Usuario {

    @Column(nullable = false)
    private String contrasena;

    @OneToMany(
            mappedBy = "identidadUsuario",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<PerfilUsuario> perfiles = new ArrayList<>();

    protected IdentidadUsuario() {
        super();
    }

    public IdentidadUsuario(String dni, String contrasena) {
        super(null, null, dni);
        this.contrasena = contrasena;
    }
    
    public IdentidadUsuario(
            String nombre,
            String apellido,
            String dni,
            String contrasena) {

        super(nombre, apellido, dni);
        this.contrasena = contrasena;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public List<PerfilUsuario> getPerfiles() {
        return java.util.Collections.unmodifiableList(perfiles);
    }

    public void agregarPerfil(PerfilUsuario perfil) {

        if (perfil == null) {
            throw new IllegalArgumentException(
                    "El perfil no puede ser null."
            );
        }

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

        if (perfil == null) {
            return;
        }

        perfiles.remove(perfil);
        perfil.setIdentidadUsuario(null);
    }
}

