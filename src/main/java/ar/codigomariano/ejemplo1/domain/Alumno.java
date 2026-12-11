
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name = "alumno")
public class Alumno {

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
    private String numeroLegajo;

    private String curso;
    private String division;
    private String turno;

    protected Alumno() {
    }

    public Alumno(
            PerfilUsuario perfilUsuario,
            String numeroLegajo,
            String curso,
            String division,
            String turno) {

        setPerfilUsuario(perfilUsuario);

        this.numeroLegajo = numeroLegajo;
        this.curso = curso;
        this.division = division;
        this.turno = turno;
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
                    "El perfil del alumno es obligatorio."
            );
        }

        if (perfilUsuario.getRol() != RolUsuario.ALUMNO) {
            throw new IllegalArgumentException(
                    "El perfil debe tener el rol ALUMNO."
            );
        }

        if (perfilUsuario.getInstitucion() == null) {
            throw new IllegalArgumentException(
                    "El perfil del alumno debe pertenecer a una institución."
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

    public String getNumeroLegajo() {
        return numeroLegajo;
    }

    public void setNumeroLegajo(String numeroLegajo) {
        this.numeroLegajo = numeroLegajo;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = curso;
    }

    public String getDivision() {
        return division;
    }

    public void setDivision(String division) {
        this.division = division;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }

    public void mostrarDatosAcademicos() {
        System.out.println("Legajo: " + numeroLegajo);
        System.out.println("Curso: " + curso);
        System.out.println("División: " + division);
        System.out.println("Turno: " + turno);
    }
}
