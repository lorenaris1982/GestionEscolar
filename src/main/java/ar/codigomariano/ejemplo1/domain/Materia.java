package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(
    name = "materia",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_materia_institucion_codigo",
            columnNames = {"institucion_id", "codigo"}
        )
    }
)
public class Materia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nombre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institucion_id", nullable = false)
    private Institucion institucion;

    @Column(nullable = false)
    private boolean activa = true;

    protected Materia() {
    }

    public Materia(
            String codigo,
            String nombre,
            Institucion institucion) {

        setCodigo(codigo);
        setNombre(nombre);
        setInstitucion(institucion);
    }

    public Long getId() {
        return id;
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre de la materia es obligatorio."
            );
        }

        if (nombre.trim().length() > 150) {
            throw new IllegalArgumentException(
                "El nombre no puede superar los 150 caracteres."
            );
        }

        this.nombre = nombre.trim();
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

        this.institucion = institucion;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}

