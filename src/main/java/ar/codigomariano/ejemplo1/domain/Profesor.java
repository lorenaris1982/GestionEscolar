
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "profesor")
public class Profesor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "perfil_usuario_id",
            nullable = false,
            unique = true
    )
    private PerfilUsuario perfilUsuario;

    @Column(nullable = false)
    private String especialidad;

    protected Profesor() {
    }

    public Profesor(
            PerfilUsuario perfilUsuario,
            String especialidad) {

        setPerfilUsuario(perfilUsuario);
        setEspecialidad(especialidad);
    }

    public Long getId() {
        return id;
    }

    public PerfilUsuario getPerfilUsuario() {
        return perfilUsuario;
    }

    public void setPerfilUsuario(PerfilUsuario perfilUsuario) {

        if (perfilUsuario == null) {
            throw new IllegalArgumentException(
                    "El perfil del profesor es obligatorio."
            );
        }

        if (perfilUsuario.getRol() != RolUsuario.PROFESOR) {
            throw new IllegalArgumentException(
                    "El perfil debe tener el rol PROFESOR."
            );
        }

        if (perfilUsuario.getInstitucion() == null) {
            throw new IllegalArgumentException(
                    "El perfil del profesor debe pertenecer a una institución."
            );
        }

        if (perfilUsuario.getIdentidadUsuario() == null) {
            throw new IllegalArgumentException(
                    "El perfil debe estar vinculado a una identidad."
            );
        }

        this.perfilUsuario = perfilUsuario;
    }

    public IdentidadUsuario getIdentidadUsuario() {
        return perfilUsuario != null
                ? perfilUsuario.getIdentidadUsuario()
                : null;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {

        if (especialidad == null || especialidad.isBlank()) {
            throw new IllegalArgumentException(
                    "La especialidad del profesor es obligatoria."
            );
        }

        this.especialidad = especialidad;
    }
}
