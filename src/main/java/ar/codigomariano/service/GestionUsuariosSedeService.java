
package ar.codigomariano.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.AlumnoRepository;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.SedeRepository;

@Service
public class GestionUsuariosSedeService {

    private final IdentidadUsuarioService identidadUsuarioService;
    private final PerfilUsuarioService perfilUsuarioService;
    private final InstitucionRepository institucionRepository;
    private final SedeRepository sedeRepository;
    private final PerfilUsuarioRepository perfilUsuarioRepository;
    private final AlumnoRepository alumnoRepository;
    private final HistorialPerfilUsuarioService historialService;

    public GestionUsuariosSedeService(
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

        validarDatosObligatorios(
                nombre, apellido, dni, contrasena, rol);

        validarRolPermitido(rol);

        Institucion institucion = obtenerInstitucion(institucionId);
        Sede sede = obtenerSedeValida(sedeId, institucion);
        Organizacion organizacion = institucion.getOrganizacion();

        validarDatosAcademicos(
                rol, numeroLegajo, curso, division, turno);

        IdentidadUsuario identidad =
                identidadUsuarioService.obtenerOCrearIdentidad(
                        nombre, apellido, dni, contrasena);

        boolean eraReactivacion =
                perfilUsuarioService.existePerfilInactivo(
                        identidad.getId(),
                        rol,
                        organizacion,
                        institucion,
                        sede);

        PerfilUsuario perfil =
                perfilUsuarioService.asignarOReactivarPerfil(
                        identidad.getId(),
                        rol,
                        organizacion,
                        institucion,
                        sede);

        guardarDatosAcademicosSiCorresponde(
                perfil, rol, numeroLegajo, curso, division, turno);

        historialService.registrarMovimiento(
                perfil,
                eraReactivacion ? "REACTIVACION" : "CREACION",
                responsableDni,
                responsableRol);

        return perfil;
    }

    @Transactional
    public PerfilUsuario asignarPerfilExistente(
            Long identidadId,
            RolUsuario rol,
            Long institucionId,
            Long sedeId,
            String numeroLegajo,
            String curso,
            String division,
            String turno,
            String responsableDni,
            String responsableRol) {

        if (identidadId == null || rol == null) {
            throw new IllegalArgumentException(
                    "Debe indicar el usuario y el rol.");
        }

        validarRolPermitido(rol);

        Institucion institucion = obtenerInstitucion(institucionId);
        Sede sede = obtenerSedeValida(sedeId, institucion);
        Organizacion organizacion = institucion.getOrganizacion();

        validarDatosAcademicos(
                rol, numeroLegajo, curso, division, turno);

        boolean eraReactivacion =
                perfilUsuarioService.existePerfilInactivo(
                        identidadId,
                        rol,
                        organizacion,
                        institucion,
                        sede);

        PerfilUsuario perfil =
                perfilUsuarioService.asignarOReactivarPerfil(
                        identidadId,
                        rol,
                        organizacion,
                        institucion,
                        sede);

        guardarDatosAcademicosSiCorresponde(
                perfil, rol, numeroLegajo, curso, division, turno);

        historialService.registrarMovimiento(
                perfil,
                eraReactivacion ? "REACTIVACION" : "ASIGNACION",
                responsableDni,
                responsableRol);

        return perfil;
    }

    @Transactional
    public void desactivarPerfil(
            Long identidadId,
            Long perfilId,
            Long institucionId,
            Long sedeId,
            String responsableDni,
            String responsableRol) {

        PerfilUsuario perfil = obtenerPerfilDeLaSede(
                identidadId, perfilId, institucionId, sedeId);

        if (!perfil.isActivo()) {
            throw new IllegalArgumentException(
                    "El perfil ya se encuentra inactivo.");
        }

        perfil.setActivo(false);
        perfilUsuarioRepository.save(perfil);

        historialService.registrarMovimiento(
                perfil,
                "DESACTIVACION",
                responsableDni,
                responsableRol);
    }

    @Transactional
    public void reactivarPerfil(
            Long identidadId,
            Long perfilId,
            Long institucionId,
            Long sedeId,
            String responsableDni,
            String responsableRol) {

        PerfilUsuario perfil = obtenerPerfilDeLaSede(
                identidadId, perfilId, institucionId, sedeId);

        if (perfil.isActivo()) {
            throw new IllegalArgumentException(
                    "El perfil ya se encuentra activo.");
        }

        perfilUsuarioService.reactivarPerfil(
                identidadId,
                perfil.getRol(),
                perfil.getOrganizacion(),
                perfil.getInstitucion(),
                perfil.getSede());

        historialService.registrarMovimiento(
                perfil,
                "REACTIVACION",
                responsableDni,
                responsableRol);
    }

    private PerfilUsuario obtenerPerfilDeLaSede(
            Long identidadId,
            Long perfilId,
            Long institucionId,
            Long sedeId) {

        if (identidadId == null || perfilId == null) {
            throw new IllegalArgumentException(
                    "Debe indicar el usuario y el perfil.");
        }

        Institucion institucion = obtenerInstitucion(institucionId);
        Sede sede = obtenerSedeValida(sedeId, institucion);

        PerfilUsuario perfil = perfilUsuarioRepository
                .findWithAmbitosById(perfilId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil indicado."));

        if (perfil.getIdentidadUsuario() == null
                || !perfil.getIdentidadUsuario().getId()
                        .equals(identidadId)) {
            throw new IllegalArgumentException(
                    "El perfil no pertenece al usuario indicado.");
        }

        if (perfil.getInstitucion() == null
                || !perfil.getInstitucion().getId()
                        .equals(institucion.getId())) {
            throw new IllegalArgumentException(
                    "El perfil no pertenece a esta institución.");
        }

        if (perfil.getSede() == null
                || !perfil.getSede().getId().equals(sede.getId())) {
            throw new IllegalArgumentException(
                    "No podés modificar perfiles de otra sede.");
        }

        validarRolPermitido(perfil.getRol());

        return perfil;
    }

    private Institucion obtenerInstitucion(Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "Debe indicar una institución.");
        }

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Institución no encontrada."));

        Organizacion organizacion = institucion.getOrganizacion();

        if (!institucion.isActiva()
                || organizacion == null
                || !organizacion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución o su organización no están disponibles.");
        }

        return institucion;
    }

    private Sede obtenerSedeValida(
            Long sedeId, Institucion institucion) {

        if (sedeId == null) {
            throw new IllegalArgumentException(
                    "Debe indicar una sede.");
        }

        Sede sede = sedeRepository.findById(sedeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sede no encontrada."));

        if (!sede.isActiva()
                || sede.getInstitucion() == null
                || !sede.getInstitucion().getId()
                        .equals(institucion.getId())) {
            throw new IllegalArgumentException(
                    "La sede no está activa o no pertenece a esta institución.");
        }

        return sede;
    }

    private void guardarDatosAcademicosSiCorresponde(
            PerfilUsuario perfil,
            RolUsuario rol,
            String numeroLegajo,
            String curso,
            String division,
            String turno) {

        if (rol != RolUsuario.ALUMNO) {
            return;
        }

        Alumno alumno = alumnoRepository
                .findByPerfilUsuarioId(perfil.getId())
                .orElseGet(() -> new Alumno(
                        perfil,
                        numeroLegajo,
                        curso,
                        division,
                        turno));

        alumnoRepository.save(alumno);
    }

    private void validarDatosObligatorios(
            String nombre,
            String apellido,
            String dni,
            String contrasena,
            RolUsuario rol) {

        if (nombre == null || nombre.isBlank()
                || apellido == null || apellido.isBlank()
                || dni == null || dni.isBlank()
                || contrasena == null || contrasena.length() < 8
                || rol == null) {
            throw new IllegalArgumentException(
                    "Debe completar los datos obligatorios. "
                    + "La contraseña debe tener al menos 8 caracteres.");
        }
    }

    private void validarRolPermitido(RolUsuario rol) {

        if (rol != RolUsuario.DIRECTIVO
                && rol != RolUsuario.PRECEPTOR
                && rol != RolUsuario.PROFESOR
                && rol != RolUsuario.ALUMNO) {
            throw new IllegalArgumentException(
                    "El Administrador de Sede solo puede gestionar "
                    + "Directivos, Preceptores, Profesores y Alumnos.");
        }
    }

    private void validarDatosAcademicos(
            RolUsuario rol,
            String numeroLegajo,
            String curso,
            String division,
            String turno) {

        if (rol == RolUsuario.ALUMNO
                && (numeroLegajo == null || numeroLegajo.isBlank()
                || curso == null || curso.isBlank()
                || division == null || division.isBlank()
                || turno == null || turno.isBlank())) {
            throw new IllegalArgumentException(
                    "Para registrar un alumno debe completar legajo, "
                    + "curso, división y turno.");
        }
    }
}
