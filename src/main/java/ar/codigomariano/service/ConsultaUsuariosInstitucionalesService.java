
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.dto.UsuarioInstitucionalDTO;
import ar.codigomariano.dto.UsuarioInstitucionalDTO.PerfilResumenDTO;
import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.repository.IdentidadUsuarioRepository;

@Service
public class ConsultaUsuariosInstitucionalesService {

    private final IdentidadUsuarioRepository identidadRepository;

    public ConsultaUsuariosInstitucionalesService(
            IdentidadUsuarioRepository identidadRepository) {
        this.identidadRepository = identidadRepository;
    }

    @Transactional(readOnly = true)
    public List<UsuarioInstitucionalDTO> listarUsuarios(
            Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "Debe indicar una institución."
            );
        }

        List<IdentidadUsuario> identidades =
                identidadRepository
                        .findDistinctByPerfiles_Institucion_IdAndPerfiles_ActivoTrue(
                                institucionId
                        );

        return identidades.stream()
                .map(identidad -> {

                    List<PerfilResumenDTO> perfiles = identidad
                            .getPerfiles()
                            .stream()
                            .filter(PerfilUsuario::isActivo)
                            .filter(perfil ->
                                    perfil.getInstitucion() != null
                                    && institucionId.equals(
                                            perfil.getInstitucion().getId()
                                    ))
                            .map(perfil -> new PerfilResumenDTO(
                                    perfil.getId(),
                                    perfil.getRol().name(),
                                    perfil.getSede() != null
                                            ? perfil.getSede().getNombre()
                                            : "Sin sede asignada",
                                    perfil.isActivo()
                            ))
                            .toList();

                    return new UsuarioInstitucionalDTO(
                            identidad.getId(),
                            identidad.getNombre(),
                            identidad.getApellido(),
                            identidad.getDni(),
                            perfiles
                    );
                })
                .toList();
    }
    
    @Transactional(readOnly = true)
    public List<UsuarioInstitucionalDTO> buscarUsuarios(Long institucionId, String busqueda) {

        if (institucionId == null) {
            throw new IllegalArgumentException("La institución es obligatoria.");
        }

        if (busqueda == null || busqueda.isBlank()) {
            return List.of();
        }

        List<IdentidadUsuario> identidades =
                identidadRepository.buscarPorInstitucion(institucionId, busqueda.trim());

        return identidades.stream()
                .map(identidad -> {
                    List<PerfilResumenDTO> perfiles = identidad.getPerfiles().stream()
                            .filter(PerfilUsuario::isActivo)
                            .filter(p -> p.getInstitucion() != null
                                    && institucionId.equals(p.getInstitucion().getId()))
                            .map(p -> new PerfilResumenDTO(
                                    p.getId(),
                                    p.getRol().name(),
                                    p.getSede() != null
                                            ? p.getSede().getNombre()
                                            : "Sin sede asignada",
                                    p.isActivo()))
                            .toList();

                    return new UsuarioInstitucionalDTO(
                            identidad.getId(),
                            identidad.getNombre(),
                            identidad.getApellido(),
                            identidad.getDni(),
                            perfiles);
                })
                .toList();
    }
    

@Transactional(readOnly = true)
public UsuarioInstitucionalDTO consultarUsuario(
        Long institucionId,
        Long identidadId) {

    if (institucionId == null || identidadId == null) {
        throw new IllegalArgumentException(
                "Debe indicar la institución y el usuario."
        );
    }

    IdentidadUsuario identidad = identidadRepository.findById(identidadId)
            .orElseThrow(() -> new IllegalArgumentException(
                    "No se encontró el usuario."
            ));

    List<PerfilResumenDTO> perfiles = identidad.getPerfiles().stream()
            .filter(perfil -> perfil.getInstitucion() != null
                    && institucionId.equals(
                            perfil.getInstitucion().getId()))
            .map(perfil -> new PerfilResumenDTO(
                    perfil.getId(),
                    perfil.getRol().name(),
                    perfil.getSede() != null
                            ? perfil.getSede().getNombre()
                            : "Sin sede asignada",
                    perfil.isActivo()
            ))
            .toList();

    /*
     * Si la persona todavía no tiene perfiles en esta institución,
     * devolvemos su identidad con una lista vacía de perfiles.
     *
     * Esto permite abrir su ficha y asignarle el primer perfil.
     */

    return new UsuarioInstitucionalDTO(
            identidad.getId(),
            identidad.getNombre(),
            identidad.getApellido(),
            identidad.getDni(),
            perfiles
    );
}

    
    @Transactional(readOnly = true)
    public List<UsuarioInstitucionalDTO> listarUsuariosPorSede(Long sedeId) {

        if (sedeId == null) {
            throw new IllegalArgumentException("Debe indicar una sede.");
        }

        List<IdentidadUsuario> identidades =
                identidadRepository
                        .findDistinctByPerfiles_Sede_IdAndPerfiles_ActivoTrue(sedeId);

        return identidades.stream()
                .map(identidad -> {

                    List<PerfilResumenDTO> perfiles = identidad.getPerfiles()
                            .stream()
                            .filter(PerfilUsuario::isActivo)
                            .filter(perfil -> perfil.getSede() != null
                                    && sedeId.equals(perfil.getSede().getId()))
                            .map(perfil -> new PerfilResumenDTO(
                                    perfil.getId(),
                                    perfil.getRol().name(),
                                    perfil.getSede().getNombre(),
                                    perfil.isActivo()))
                            .toList();

                    return new UsuarioInstitucionalDTO(
                            identidad.getId(),
                            identidad.getNombre(),
                            identidad.getApellido(),
                            identidad.getDni(),
                            perfiles);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioInstitucionalDTO> buscarUsuariosPorSede(
            Long sedeId, String busqueda) {

        if (sedeId == null) {
            throw new IllegalArgumentException("Debe indicar una sede.");
        }

        if (busqueda == null || busqueda.isBlank()) {
            return List.of();
        }

        List<IdentidadUsuario> identidades =
                identidadRepository.buscarPorSede(sedeId, busqueda.trim());

        return identidades.stream()
                .map(identidad -> {

                    List<PerfilResumenDTO> perfiles = identidad.getPerfiles()
                            .stream()
                            .filter(PerfilUsuario::isActivo)
                            .filter(perfil -> perfil.getSede() != null
                                    && sedeId.equals(perfil.getSede().getId()))
                            .map(perfil -> new PerfilResumenDTO(
                                    perfil.getId(),
                                    perfil.getRol().name(),
                                    perfil.getSede().getNombre(),
                                    perfil.isActivo()))
                            .toList();

                    return new UsuarioInstitucionalDTO(
                            identidad.getId(),
                            identidad.getNombre(),
                            identidad.getApellido(),
                            identidad.getDni(),
                            perfiles);
                })
                .toList();
    }


@Transactional(readOnly = true)
public UsuarioInstitucionalDTO consultarUsuarioPorSede(
        Long sedeId, Long identidadId) {

    if (sedeId == null || identidadId == null) {
        throw new IllegalArgumentException(
                "Debe indicar la sede y el usuario.");
    }

    IdentidadUsuario identidad = identidadRepository.findById(identidadId)
            .orElseThrow(() -> new IllegalArgumentException(
                    "No se encontró el usuario."));

    List<PerfilResumenDTO> perfiles = identidad.getPerfiles().stream()
            .filter(perfil -> perfil.getSede() != null
                    && sedeId.equals(perfil.getSede().getId()))
            .map(perfil -> new PerfilResumenDTO(
                    perfil.getId(),
                    perfil.getRol().name(),
                    perfil.getSede().getNombre(),
                    perfil.isActivo()))
            .toList();

    // Si no tiene perfiles en esta sede, se devuelve
    // igualmente la identidad con una lista vacía.
    return new UsuarioInstitucionalDTO(
            identidad.getId(),
            identidad.getNombre(),
            identidad.getApellido(),
            identidad.getDni(),
            perfiles);
}

    

@Transactional(readOnly = true)
public UsuarioInstitucionalDTO buscarIdentidadPorDniEnInstitucion(
        Long institucionId, String dni) {

    if (institucionId == null || dni == null || dni.isBlank()) {
        throw new IllegalArgumentException(
                "Debe indicar la institución y el DNI.");
    }

    IdentidadUsuario identidad = identidadRepository.findByDni(dni.trim())
            .orElseThrow(() -> new IllegalArgumentException(
                    "No existe una persona registrada con ese DNI."));

    List<PerfilResumenDTO> perfiles = identidad.getPerfiles().stream()
            .filter(perfil -> perfil.getInstitucion() != null
                    && institucionId.equals(perfil.getInstitucion().getId()))
            .map(perfil -> new PerfilResumenDTO(
                    perfil.getId(),
                    perfil.getRol().name(),
                    perfil.getSede() != null
                            ? perfil.getSede().getNombre()
                            : "Sin sede asignada",
                    perfil.isActivo()))
            .toList();

    return new UsuarioInstitucionalDTO(
            identidad.getId(),
            identidad.getNombre(),
            identidad.getApellido(),
            identidad.getDni(),
            perfiles);
}

@Transactional(readOnly = true)
public UsuarioInstitucionalDTO buscarIdentidadPorDniEnSede(
        Long sedeId, String dni) {

    if (sedeId == null || dni == null || dni.isBlank()) {
        throw new IllegalArgumentException(
                "Debe indicar la sede y el DNI.");
    }

    IdentidadUsuario identidad = identidadRepository.findByDni(dni.trim())
            .orElseThrow(() -> new IllegalArgumentException(
                    "No existe una persona registrada con ese DNI."));

    List<PerfilResumenDTO> perfiles = identidad.getPerfiles().stream()
            .filter(perfil -> perfil.getSede() != null
                    && sedeId.equals(perfil.getSede().getId()))
            .map(perfil -> new PerfilResumenDTO(
                    perfil.getId(),
                    perfil.getRol().name(),
                    perfil.getSede().getNombre(),
                    perfil.isActivo()))
            .toList();

    return new UsuarioInstitucionalDTO(
            identidad.getId(),
            identidad.getNombre(),
            identidad.getApellido(),
            identidad.getDni(),
            perfiles);
}

}

