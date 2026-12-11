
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
import ar.codigomariano.repository.PerfilUsuarioRepository;

@Service
public class PerfilUsuarioService {

    private final IdentidadUsuarioRepository identidadRepository;
    private final PerfilUsuarioRepository perfilUsuarioRepository;

    public PerfilUsuarioService(
            IdentidadUsuarioRepository identidadRepository,
            PerfilUsuarioRepository perfilUsuarioRepository) {
    	
        this.identidadRepository = identidadRepository;
        this.perfilUsuarioRepository = perfilUsuarioRepository;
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

        PerfilUsuario perfilGuardado = perfilUsuarioRepository.save(perfil);

        return perfilGuardado;
    }
    
    @Transactional
    public PerfilUsuario asignarOReactivarPerfil(
            Long identidadId,
            RolUsuario rol,
            Organizacion organizacion,
            Institucion institucion,
            Sede sede) {

        IdentidadUsuario identidad = buscarIdentidad(identidadId);

        validarAmbito(rol, organizacion, institucion, sede);

        PerfilUsuario existente = identidad.getPerfiles().stream()
                .filter(p -> p.getRol() == rol)
                .filter(p -> mismoAmbito(
                        p, organizacion, institucion, sede))
                .findFirst()
                .orElse(null);

        if (existente != null) {

            if (existente.isActivo()) {
                throw new IllegalArgumentException(
                        "La persona ya tiene asignado este perfil en el mismo ámbito."
                );
            }

            existente.setActivo(true);
            identidadRepository.save(identidad);

            return existente;
        }

        PerfilUsuario nuevo = new PerfilUsuario(
                rol,
                organizacion,
                institucion,
                sede
        );

        identidad.agregarPerfil(nuevo);

        PerfilUsuario nuevoGuardado =
                perfilUsuarioRepository.save(nuevo);

        return nuevoGuardado;
    }
    
    @Transactional(readOnly = true)
    public boolean existePerfilInactivo(
            Long identidadId,
            RolUsuario rol,
            Organizacion organizacion,
            Institucion institucion,
            Sede sede) {

        IdentidadUsuario identidad = buscarIdentidad(identidadId);

        return identidad.getPerfiles().stream()
                .filter(p -> p.getRol() == rol)
                .filter(p -> mismoAmbito(p, organizacion, institucion, sede))
                .anyMatch(p -> !p.isActivo());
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

        perfil.setActivo(false);

        identidadRepository.save(identidad);
    }
    
    @Transactional
    public void reactivarPerfil(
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
                                "No existe este perfil en el ámbito indicado."
                        ));

        if (perfil.isActivo()) {
            throw new IllegalArgumentException(
                    "El perfil ya se encuentra activo."
            );
        }

        perfil.setActivo(true);

        identidadRepository.save(identidad);
    }

    @Transactional(readOnly = true)
    public List<PerfilUsuario> consultarPerfiles(Long identidadId) {
        IdentidadUsuario identidad = buscarIdentidad(identidadId);

        return identidad.getPerfiles().stream()
                .filter(PerfilUsuario::isActivo)
                .toList();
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
                if (institucion == null || sede == null) {
                    throw new IllegalArgumentException(
                            "El administrador de sede requiere una institución y una sede."
                    );
                }
                validarInstitucionDeSede(institucion, sede);
                validarOrganizacionDeInstitucion(
                        organizacion, institucion);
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

        if (organizacion == null || institucion == null) {
            throw new IllegalArgumentException(
                    "La organización y la institución son obligatorias."
            );
        }

        if (!organizacion.isActiva()) {
            throw new IllegalArgumentException(
                    "La organización se encuentra suspendida."
            );
        }

        if (!institucion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución se encuentra suspendida."
            );
        }

        if (institucion.getOrganizacion() == null
                || !mismaEntidad(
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

        if (institucion == null || sede == null) {
            throw new IllegalArgumentException(
                    "La institución y la sede son obligatorias."
            );
        }
        
        if (!sede.isActiva()) {
            throw new IllegalArgumentException(
                    "No se puede asignar un perfil a una sede inactiva."
            );
        }

        if (!institucion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución se encuentra suspendida."
            );
        }

        if (sede.getInstitucion() == null
                || !mismaEntidad(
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

