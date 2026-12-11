
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "historial_perfil_usuario")
public class HistorialPerfilUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long identidadUsuarioId;

    @Column(nullable = false, length = 20)
    private String dniUsuario;

    @Column(nullable = false, length = 100)
    private String nombreUsuario;

    @Column(nullable = false, length = 100)
    private String apellidoUsuario;

    @Column(nullable = false)
    private Long perfilUsuarioId;

    @Column(nullable = false, length = 50)
    private String rol;

    @Column(nullable = false, length = 30)
    private String accion;

    private Long institucionId;

    @Column(length = 150)
    private String nombreInstitucion;

    private Long sedeId;

    @Column(length = 150)
    private String nombreSede;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column(nullable = false, length = 20)
    private String responsableDni;

    @Column(nullable = false, length = 50)
    private String responsableRol;

    protected HistorialPerfilUsuario() {
    }

    public HistorialPerfilUsuario(
            Long identidadUsuarioId,
            String dniUsuario,
            String nombreUsuario,
            String apellidoUsuario,
            Long perfilUsuarioId,
            String rol,
            String accion,
            Long institucionId,
            String nombreInstitucion,
            Long sedeId,
            String nombreSede,
            LocalDateTime fechaHora,
            String responsableDni,
            String responsableRol) {

        this.identidadUsuarioId = identidadUsuarioId;
        this.dniUsuario = dniUsuario;
        this.nombreUsuario = nombreUsuario;
        this.apellidoUsuario = apellidoUsuario;
        this.perfilUsuarioId = perfilUsuarioId;
        this.rol = rol;
        this.accion = accion;
        this.institucionId = institucionId;
        this.nombreInstitucion = nombreInstitucion;
        this.sedeId = sedeId;
        this.nombreSede = nombreSede;
        this.fechaHora = fechaHora;
        this.responsableDni = responsableDni;
        this.responsableRol = responsableRol;
    }

    public Long getId() {
        return id;
    }

    public Long getIdentidadUsuarioId() {
        return identidadUsuarioId;
    }

    public String getDniUsuario() {
        return dniUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getApellidoUsuario() {
        return apellidoUsuario;
    }

    public Long getPerfilUsuarioId() {
        return perfilUsuarioId;
    }

    public String getRol() {
        return rol;
    }

    public String getAccion() {
        return accion;
    }

    public Long getInstitucionId() {
        return institucionId;
    }

    public String getNombreInstitucion() {
        return nombreInstitucion;
    }

    public Long getSedeId() {
        return sedeId;
    }

    public String getNombreSede() {
        return nombreSede;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public String getResponsableDni() {
        return responsableDni;
    }

    public String getResponsableRol() {
        return responsableRol;
    }
}
