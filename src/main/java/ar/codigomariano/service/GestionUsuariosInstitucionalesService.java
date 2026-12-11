
package ar.codigomariano.service;

import org.springframework.stereotype.Service;


import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.SedeRepository;

import ar.codigomariano.repository.PerfilUsuarioRepository;

import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.repository.AlumnoRepository;

@Service
public class GestionUsuariosInstitucionalesService {

    private final IdentidadUsuarioService identidadUsuarioService;
    private final PerfilUsuarioService perfilUsuarioService;
    private final InstitucionRepository institucionRepository;
    private final SedeRepository sedeRepository;
    private final PerfilUsuarioRepository perfilUsuarioRepository;
    private final HistorialPerfilUsuarioService historialService;
    private final AlumnoRepository alumnoRepository;

    public GestionUsuariosInstitucionalesService(
            IdentidadUsuarioService identidadUsuarioService,
            PerfilUsuarioService perfilUsuarioService,
            InstitucionRepository institucionRepository,
            SedeRepository sedeRepository,
            PerfilUsuarioRepository perfilUsuarioRepository,
            AlumnoRepository alumnoRepository,
            HistorialPerfilUsuarioService historialService) {

        this.identidadUsuarioService = identidadUsuarioService;
        this.perfilUsuarioService = perfilUsuarioService;
        this.institucionRepository = institucionRepository;
        this.sedeRepository = sedeRepository;
        this.perfilUsuarioRepository = perfilUsuarioRepository;
        this.alumnoRepository = alumnoRepository;
        this.historialService = historialService;
    }

    @Transactional
    public PerfilUsuario registrarUsuario(
            String nombre,
            String apellido,
            String dni,
            String contrasena,
            RolUsuario rol,
            Long institucionId,
            Long sedeId,
            String numeroLegajo,
            String curso,
            String division,
            String turno,
            String responsableDni,
            String responsableRol) {

        if (nombre == null || nombre.isBlank()
                || apellido == null || apellido.isBlank()
                || dni == null || dni.isBlank()
                || contrasena == null || contrasena.length() < 8
                || rol == null
                || institucionId == null) {

            throw new IllegalArgumentException(
                    "Debe completar los datos obligatorios. "
                    + "La contraseña debe tener al menos 8 caracteres."
            );
        }

        if (rol != RolUsuario.DIRECTIVO
                && rol != RolUsuario.PRECEPTOR
                && rol != RolUsuario.PROFESOR
                && rol != RolUsuario.ALUMNO) {

            throw new IllegalArgumentException(
                    "El Administrador Institucional solo puede registrar "
                    + "Directivos, Preceptores, Profesores y Alumnos."
            );
        }

        if (rol == RolUsuario.ALUMNO
                && (numeroLegajo == null || numeroLegajo.isBlank()
                || curso == null || curso.isBlank()
                || division == null || division.isBlank()
                || turno == null || turno.isBlank())) {

            throw new IllegalArgumentException(
                    "Para registrar un alumno debe completar legajo, "
                    + "curso, división y turno."
            );
        }

        Institucion institucion = institucionRepository.findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Institución no encontrada."
                ));

        Organizacion organizacion = institucion.getOrganizacion();

        if (organizacion == null
                || !institucion.isActiva()
                || !organizacion.isActiva()) {

            throw new IllegalArgumentException(
                    "La institución o su organización no están disponibles."
            );
        }

        Sede sede = null;

        if (sedeId != null) {
            sede = sedeRepository.findById(sedeId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Sede no encontrada."
                    ));

            if (!sede.isActiva()) {
                throw new IllegalArgumentException(
                        "No se puede asignar un usuario a una sede inactiva."
                );
            }

            if (sede.getInstitucion() == null
                    || !sede.getInstitucion().getId()
                            .equals(institucion.getId())) {

                throw new IllegalArgumentException(
                        "La sede no pertenece a esta institución."
                );
            }
        }

        IdentidadUsuario identidad =
                identidadUsuarioService.obtenerOCrearIdentidad(
                        nombre,
                        apellido,
                        dni,
                        contrasena
                );

        PerfilUsuario perfil = perfilUsuarioService.asignarPerfil(
                identidad.getId(),
                rol,
                organizacion,
                institucion,
                sede
        );

        if (rol == RolUsuario.ALUMNO) {

            Alumno alumno = new Alumno(
                    perfil,
                    numeroLegajo,
                    curso,
                    division,
                    turno
            );

            alumnoRepository.save(alumno);
        }

        historialService.registrarMovimiento(
                perfil,
                "CREACION",
                responsableDni,
                responsableRol
        );

        return perfil;
    }
    

@Transactional
public PerfilUsuario asignarPerfilExistente(
        Long identidadId,
        RolUsuario rol,
        Long institucionId,
        Long sedeId,
        String responsableDni,
        String responsableRol) {

    if (identidadId == null || rol == null || institucionId == null) {
        throw new IllegalArgumentException(
                "Debe indicar el usuario, el rol y la institución."
        );
    }

    if (rol != RolUsuario.DIRECTIVO
            && rol != RolUsuario.PRECEPTOR
            && rol != RolUsuario.PROFESOR
            && rol != RolUsuario.ALUMNO) {

        throw new IllegalArgumentException(
                "El Administrador Institucional solo puede asignar "
                + "Directivos, Preceptores, Profesores y Alumnos."
        );
    }

    Institucion institucion = institucionRepository.findById(institucionId)
            .orElseThrow(() -> new IllegalArgumentException(
                    "Institución no encontrada."
            ));

    Organizacion organizacion = institucion.getOrganizacion();

    if (!institucion.isActiva()
            || organizacion == null
            || !organizacion.isActiva()) {

        throw new IllegalArgumentException(
                "La institución o su organización no están disponibles."
        );
    }

    Sede sede = null;

    if (sedeId != null) {
        sede = sedeRepository.findById(sedeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sede no encontrada."
                ));

        if (!sede.isActiva()
                || sede.getInstitucion() == null
                || !sede.getInstitucion().getId().equals(institucionId)) {

            throw new IllegalArgumentException(
                    "La sede no está activa o no pertenece a esta institución."
            );
        }
    }

    boolean eraReactivacion = perfilUsuarioService.existePerfilInactivo(
            identidadId,
            rol,
            organizacion,
            institucion,
            sede
    );

    PerfilUsuario perfil = perfilUsuarioService.asignarOReactivarPerfil(
            identidadId,
            rol,
            organizacion,
            institucion,
            sede
    );

    historialService.registrarMovimiento(
            perfil,
            eraReactivacion ? "REACTIVACION" : "ASIGNACION",
            responsableDni,
            responsableRol
    );

    return perfil;
}
    
    @Transactional
    public void desactivarPerfilInstitucional(
            Long identidadId,
            Long perfilId,
            Long institucionId,
            String responsableDni,
            String responsableRol) {

        if (identidadId == null || perfilId == null || institucionId == null) {
            throw new IllegalArgumentException(
                    "Debe indicar el usuario, el perfil y la institución."
            );
        }

        PerfilUsuario perfil = perfilUsuarioRepository
                .findWithAmbitosById(perfilId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil indicado."
                ));

        if (perfil.getIdentidadUsuario() == null
                || !perfil.getIdentidadUsuario().getId().equals(identidadId)) {

            throw new IllegalArgumentException(
                    "El perfil no pertenece al usuario indicado."
            );
        }

        if (perfil.getInstitucion() == null
                || !perfil.getInstitucion().getId().equals(institucionId)) {

            throw new IllegalArgumentException(
                    "No podés modificar perfiles de otra institución."
            );
        }

        if (perfil.getRol() != RolUsuario.DIRECTIVO
                && perfil.getRol() != RolUsuario.PRECEPTOR
                && perfil.getRol() != RolUsuario.PROFESOR
                && perfil.getRol() != RolUsuario.ALUMNO) {

            throw new IllegalArgumentException(
                    "No tenés autorización para desactivar este perfil."
            );
        }

        if (!perfil.isActivo()) {
            throw new IllegalArgumentException(
                    "El perfil ya se encuentra inactivo."
            );
        }

        perfil.setActivo(false);
        perfilUsuarioRepository.save(perfil);
        
        historialService.registrarMovimiento(
                perfil,
                "DESACTIVACION",
                responsableDni,
                responsableRol
        );
    
}
 
    
    @Transactional
    public void reactivarPerfilInstitucional(
            Long identidadId,
            Long perfilId,
            Long institucionId,
            String responsableDni,
            String responsableRol) {

        if (identidadId == null || perfilId == null || institucionId == null) {
            throw new IllegalArgumentException(
                    "Debe indicar el usuario, el perfil y la institución."
            );
        }

        PerfilUsuario perfil = perfilUsuarioRepository
                .findWithAmbitosById(perfilId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil indicado."
                ));

        if (perfil.getIdentidadUsuario() == null
                || !perfil.getIdentidadUsuario().getId().equals(identidadId)) {
            throw new IllegalArgumentException(
                    "El perfil no pertenece al usuario indicado."
            );
        }

        if (perfil.getInstitucion() == null
                || !perfil.getInstitucion().getId().equals(institucionId)) {
            throw new IllegalArgumentException(
                    "No podés modificar perfiles de otra institución."
            );
        }

        if (perfil.getRol() != RolUsuario.DIRECTIVO
                && perfil.getRol() != RolUsuario.PRECEPTOR
                && perfil.getRol() != RolUsuario.PROFESOR
                && perfil.getRol() != RolUsuario.ALUMNO) {
            throw new IllegalArgumentException(
                    "No tenés autorización para reactivar este perfil."
            );
        }

        if (perfil.isActivo()) {
            throw new IllegalArgumentException(
                    "El perfil ya se encuentra activo."
            );
        }

        perfilUsuarioService.reactivarPerfil(
                identidadId,
                perfil.getRol(),
                perfil.getOrganizacion(),
                perfil.getInstitucion(),
                perfil.getSede()
        );
        
        historialService.registrarMovimiento(
                perfil,
                "REACTIVACION",
                responsableDni,
                responsableRol
        );
    }

}
