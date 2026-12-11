
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "asistencia",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_asistencia_integracion_fecha",
            columnNames = {"integracion_grupo_academico_id", "fecha"}
        )
    }
)
public class Asistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "integracion_grupo_academico_id",
        nullable = false
    )
    private IntegracionGrupoAcademico integracionGrupoAcademico;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoAsistencia estado;

    @Column(length = 1000)
    private String observacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_usuario_id", nullable = false)
    private PerfilUsuario perfilUsuario;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    protected Asistencia() {
    }

    public Asistencia(
            IntegracionGrupoAcademico integracionGrupoAcademico,
            LocalDate fecha,
            EstadoAsistencia estado,
            PerfilUsuario perfilUsuario,
            LocalDateTime fechaRegistro) {

        setIntegracionGrupoAcademico(integracionGrupoAcademico);
        setFecha(fecha);
        setEstado(estado);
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

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException(
                "La fecha de asistencia es obligatoria."
            );
        }

        this.fecha = fecha;
    }

    public EstadoAsistencia getEstado() {
        return estado;
    }

    public void setEstado(EstadoAsistencia estado) {
        if (estado == null) {
            throw new IllegalArgumentException(
                "El estado de asistencia es obligatorio."
            );
        }

        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        if (observacion != null && observacion.length() > 1000) {
            throw new IllegalArgumentException(
                "La observación no puede superar los 1000 caracteres."
            );
        }

        this.observacion = observacion == null
                || observacion.isBlank()
                ? null
                : observacion.trim();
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
