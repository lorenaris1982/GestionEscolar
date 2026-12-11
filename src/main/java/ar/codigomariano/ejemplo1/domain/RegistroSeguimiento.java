
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "registro_seguimiento")
public class RegistroSeguimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "integracion_grupo_academico_id",
        nullable = false
    )
    private IntegracionGrupoAcademico integracionGrupoAcademico;

    @Enumerated(EnumType.STRING)
    @Column(name = "dimension", nullable = false, length = 50)
    private DimensionSeguimiento dimension;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_registro", nullable = false, length = 40)
    private TipoRegistroSeguimiento tipoRegistro;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @Column(nullable = false)
    private LocalDate fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_usuario_id", nullable = false)
    private PerfilUsuario perfilUsuario;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    protected RegistroSeguimiento() {
    }

    public RegistroSeguimiento(
            IntegracionGrupoAcademico integracionGrupoAcademico,
            DimensionSeguimiento dimension,
            TipoRegistroSeguimiento tipoRegistro,
            String descripcion,
            LocalDate fecha,
            PerfilUsuario perfilUsuario,
            LocalDateTime fechaRegistro) {

        setIntegracionGrupoAcademico(integracionGrupoAcademico);
        setDimension(dimension);
        setTipoRegistro(tipoRegistro);
        setDescripcion(descripcion);
        setFecha(fecha);
        setPerfilUsuario(perfilUsuario);
        setFechaRegistro(fechaRegistro);
    }

    public Long getId() {
        return id;
    }

    public IntegracionGrupoAcademico getIntegracionGrupoAcademico() {
        return integracionGrupoAcademico;
    }

    public void setIntegracionGrupoAcademico(
            IntegracionGrupoAcademico integracionGrupoAcademico) {

        if (integracionGrupoAcademico == null) {
            throw new IllegalArgumentException(
                "La integración del grupo académico es obligatoria."
            );
        }

        this.integracionGrupoAcademico = integracionGrupoAcademico;
    }

    public DimensionSeguimiento getDimension() {
        return dimension;
    }

    public void setDimension(DimensionSeguimiento dimension) {
        if (dimension == null) {
            throw new IllegalArgumentException(
                "La dimensión del seguimiento es obligatoria."
            );
        }

        this.dimension = dimension;
    }

    public TipoRegistroSeguimiento getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(TipoRegistroSeguimiento tipoRegistro) {
        if (tipoRegistro == null) {
            throw new IllegalArgumentException(
                "El tipo de registro es obligatorio."
            );
        }

        this.tipoRegistro = tipoRegistro;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException(
                "La descripción del seguimiento es obligatoria."
            );
        }

        if (descripcion.trim().length() > 2000) {
            throw new IllegalArgumentException(
                "La descripción no puede superar los 2000 caracteres."
            );
        }

        this.descripcion = descripcion.trim();
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException(
                "La fecha del seguimiento es obligatoria."
            );
        }

        this.fecha = fecha;
    }

    public PerfilUsuario getPerfilUsuario() {
        return perfilUsuario;
    }

    public void setPerfilUsuario(PerfilUsuario perfilUsuario) {
        if (perfilUsuario == null) {
            throw new IllegalArgumentException(
                "El perfil responsable del registro es obligatorio."
            );
        }

        this.perfilUsuario = perfilUsuario;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        if (fechaRegistro == null) {
            throw new IllegalArgumentException(
                "La fecha y hora de registro son obligatorias."
            );
        }

        this.fechaRegistro = fechaRegistro;
    }
}
