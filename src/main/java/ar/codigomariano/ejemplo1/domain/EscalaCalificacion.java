package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(
    name = "escala_calificacion",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_escala_configuracion_nombre",
            columnNames = {"configuracion_evaluacion_id", "nombre"}
        )
    }
)
public class EscalaCalificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "configuracion_evaluacion_id", nullable = false)
    private ConfiguracionEvaluacion configuracionEvaluacion;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @Column(nullable = false)
    private boolean activa = true;

    protected EscalaCalificacion() {
    }

    public EscalaCalificacion(
            ConfiguracionEvaluacion configuracionEvaluacion,
            String nombre,
            String descripcion) {

        setConfiguracionEvaluacion(configuracionEvaluacion);
        setNombre(nombre);
        setDescripcion(descripcion);
    }

    public Long getId() {
        return id;
    }

    public ConfiguracionEvaluacion getConfiguracionEvaluacion() {
        return configuracionEvaluacion;
    }

    public void setConfiguracionEvaluacion(
            ConfiguracionEvaluacion configuracionEvaluacion) {

        if (configuracionEvaluacion == null) {
            throw new IllegalArgumentException(
                "La configuración de evaluación es obligatoria."
            );
        }

        this.configuracionEvaluacion = configuracionEvaluacion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre de la escala es obligatorio."
            );
        }

        if (nombre.trim().length() > 100) {
            throw new IllegalArgumentException(
                "El nombre no puede superar los 100 caracteres."
            );
        }

        this.nombre = nombre.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion != null && descripcion.length() > 300) {
            throw new IllegalArgumentException(
                "La descripción no puede superar los 300 caracteres."
            );
        }

        this.descripcion = descripcion;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}