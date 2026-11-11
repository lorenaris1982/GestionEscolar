
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.IdentidadUsuarioRepository;

@Service
public class PerfilUsuarioService {

    private final IdentidadUsuarioRepository identidadRepository;

    public PerfilUsuarioService(
            IdentidadUsuarioRepository identidadRepository) {
        this.identidadRepository = identidadRepository;
    }

    @Transactional
    public PerfilUsuario asignarPerfil(
            Long identidadId,
            RolUsuario rol,
            Organizacion organizacion,
            Institucion institucion,
            Sede sede) {

        IdentidadUsuario identidad = buscarIdentidad(identidadId);

        validarAmbito(rol, organizacion, institucion, sede);

        PerfilUsuario perfil = new PerfilUsuario(
                rol,
                organizacion,
                institucion,
                sede
        );

        identidad.agregarPerfil(perfil);

        identidadRepository.save(identidad);

        return perfil;
    }

    @Transactional
    public void quitarPerfil(
            Long identidadId,
            RolUsuario rol,
            Organizacion organizacion,
            Institucion institucion,
            Sede sede) {

        IdentidadUsuario identidad = buscarIdentidad(identidadId);

        validarAmbito(rol, organizacion, institucion, sede);

        PerfilUsuario perfil = identidad.getPerfiles().stream()
                .filter(p -> p.getRol() == rol)
                .filter(p -> mismoAmbito(
                        p, organizacion, institucion, sede))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La identidad no tiene asignado este perfil en el ámbito indicado."
                        ));

        identidad.quitarPerfil(perfil);

        identidadRepository.save(identidad);
    }

    @Transactional(readOnly = true)
    public List<PerfilUsuario> consultarPerfiles(Long identidadId) {

        IdentidadUsuario identidad = buscarIdentidad(identidadId);

        return identidad.getPerfiles();
    }

    private IdentidadUsuario buscarIdentidad(Long identidadId) {

        return identidadRepository.findById(identidadId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Identidad no encontrada."
                        ));
    }

    private void validarAmbito(
            RolUsuario rol,
            Organizacion organizacion,
            Institucion institucion,
            Sede sede) {

        if (rol == null) {
            throw new IllegalArgumentException(
                    "Debe indicar un rol."
            );
        }

        switch (rol) {

            case ADMINISTRADOR_GENERAL:

                if (organizacion != null
                        || institucion != null
                        || sede != null) {

                    throw new IllegalArgumentException(
                            "El administrador general no debe tener un ámbito asignado."
                    );
                }
                break;

            case ADMINISTRADOR_ORGANIZACION:

                if (organizacion == null
                        || institucion != null
                        || sede != null) {

                    throw new IllegalArgumentException(
                            "El administrador de organización requiere una organización y no debe tener institución ni sede."
                    );
                }
                break;

            case ADMINISTRADOR_INSTITUCIONAL:

                if (institucion == null || sede != null) {

                    throw new IllegalArgumentException(
                            "El administrador institucional requiere una institución y no debe tener una sede específica."
                    );
                }

                validarOrganizacionDeInstitucion(
                        organizacion, institucion);
                break;

            case ADMINISTRADOR_SEDE:

                if (sede == null) {

                    throw new IllegalArgumentException(
                            "El administrador de sede requiere una sede."
                    );
                }

                validarInstitucionDeSede(institucion, sede);

                validarOrganizacionDeInstitucion(
                        organizacion, sede.getInstitucion());
                break;

            case DIRECTIVO:
            case PRECEPTOR:
            case PROFESOR:
            case ALUMNO:

                if (institucion == null) {

                    throw new IllegalArgumentException(
                            "Este perfil requiere una institución."
                    );
                }

                validarOrganizacionDeInstitucion(
                        organizacion, institucion);

                if (sede != null) {
                    validarInstitucionDeSede(institucion, sede);
                }
                break;

            default:
                throw new IllegalArgumentException(
                        "Rol no reconocido."
                );
        }
    }

    private void validarOrganizacionDeInstitucion(
            Organizacion organizacion,
            Institucion institucion) {

        if (organizacion != null
                && institucion.getOrganizacion() != null
                && !mismaEntidad(
                        organizacion.getId(),
                        institucion.getOrganizacion().getId())) {

            throw new IllegalArgumentException(
                    "La institución no pertenece a la organización indicada."
            );
        }
    }

    private void validarInstitucionDeSede(
            Institucion institucion,
            Sede sede) {

        if (institucion != null
                && sede.getInstitucion() != null
                && !mismaEntidad(
                        institucion.getId(),
                        sede.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La sede no pertenece a la institución indicada."
            );
        }
    }

    private boolean mismoAmbito(
            PerfilUsuario perfil,
            Organizacion organizacion,
            Institucion institucion,
            Sede sede) {

        return mismaEntidad(
                    perfil.getOrganizacion() == null
                            ? null : perfil.getOrganizacion().getId(),
                    organizacion == null ? null : organizacion.getId())
                && mismaEntidad(
                    perfil.getInstitucion() == null
                            ? null : perfil.getInstitucion().getId(),
                    institucion == null ? null : institucion.getId())
                && mismaEntidad(
                    perfil.getSede() == null
                            ? null : perfil.getSede().getId(),
                    sede == null ? null : sede.getId());
    }

    private boolean mismaEntidad(Long idA, Long idB) {

        return idA == null
                ? idB == null
                : idA.equals(idB);
    }
}

