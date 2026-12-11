
package ar.codigomariano.dto;

import java.util.List;

public class UsuarioInstitucionalDTO {

    private Long identidadId;
    private String nombre;
    private String apellido;
    private String dni;
    private List<PerfilResumenDTO> perfiles;

    public UsuarioInstitucionalDTO(
            Long identidadId,
            String nombre,
            String apellido,
            String dni,
            List<PerfilResumenDTO> perfiles) {

        this.identidadId = identidadId;
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.perfiles = perfiles;
    }

    public Long getIdentidadId() {
        return identidadId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getDni() {
        return dni;
    }

    public List<PerfilResumenDTO> getPerfiles() {
        return perfiles;
    }

    public record PerfilResumenDTO(
            Long perfilId,
            String rol,
            String nombreSede,
            boolean activo) {
    }
}
