
package ar.codigomariano.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.AsignacionDocente;
import ar.codigomariano.ejemplo1.domain.AsignacionPreceptor;
import ar.codigomariano.ejemplo1.domain.DimensionSeguimiento;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionDocente;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionPreceptor;
import ar.codigomariano.ejemplo1.domain.EstadoIntegracionGrupo;
import ar.codigomariano.ejemplo1.domain.IntegracionGrupoAcademico;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RegistroSeguimiento;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.TipoRegistroSeguimiento;

import ar.codigomariano.repository.AsignacionDocenteRepository;
import ar.codigomariano.repository.AsignacionPreceptorRepository;
import ar.codigomariano.repository.IntegracionGrupoAcademicoRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.RegistroSeguimientoRepository;

@Service
@Transactional
public class RegistroSeguimientoService {

    private final RegistroSeguimientoRepository registroSeguimientoRepository;
    private final IntegracionGrupoAcademicoRepository integracionGrupoAcademicoRepository;
    private final PerfilUsuarioRepository perfilUsuarioRepository;
    private final AsignacionDocenteRepository asignacionDocenteRepository;
    private final AsignacionPreceptorRepository asignacionPreceptorRepository;

    public RegistroSeguimientoService(
            RegistroSeguimientoRepository registroSeguimientoRepository,
            IntegracionGrupoAcademicoRepository integracionGrupoAcademicoRepository,
            PerfilUsuarioRepository perfilUsuarioRepository,
            AsignacionDocenteRepository asignacionDocenteRepository,
            AsignacionPreceptorRepository asignacionPreceptorRepository) {

        this.registroSeguimientoRepository = registroSeguimientoRepository;
        this.integracionGrupoAcademicoRepository = integracionGrupoAcademicoRepository;
        this.perfilUsuarioRepository = perfilUsuarioRepository;
        this.asignacionDocenteRepository = asignacionDocenteRepository;
        this.asignacionPreceptorRepository = asignacionPreceptorRepository;
    }

    // =====================================================
    // REGISTRAR SEGUIMIENTO
    // =====================================================

    public RegistroSeguimiento registrar(
            Long integracionId,
            Long perfilUsuarioId,
            Long institucionId,
            DimensionSeguimiento dimension,
            TipoRegistroSeguimiento tipoRegistro,
            String descripcion,
            LocalDate fecha) {

        validarDatos(
                integracionId,
                perfilUsuarioId,
                institucionId,
                dimension,
                tipoRegistro,
                descripcion,
                fecha
        );

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                perfilUsuarioId,
                institucionId
        );

        IntegracionGrupoAcademico integracion =
                integracionGrupoAcademicoRepository.findById(integracionId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No se encontró la integración del alumno con el grupo."));

        validarIntegracion(integracion, institucionId, fecha);

        if (perfil.getRol() == RolUsuario.PROFESOR) {

            validarAsignacionProfesor(
                    perfil,
                    integracion,
                    institucionId,
                    fecha
            );

        } else if (perfil.getRol() == RolUsuario.PRECEPTOR) {

            validarAsignacionPreceptor(
                    perfil,
                    integracion,
                    fecha
            );

        } else {
            throw new IllegalStateException(
                    "Solamente un Profesor o Preceptor puede registrar seguimientos.");
        }

        RegistroSeguimiento registro = new RegistroSeguimiento(
                integracion,
                dimension,
                tipoRegistro,
                descripcion.trim(),
                fecha,
                perfil,
                LocalDateTime.now()
        );

        return registroSeguimientoRepository.save(registro);
    }

    // =====================================================
    // LISTAR ALUMNOS HABILITADOS PARA EL PROFESOR
    // =====================================================

    @Transactional(readOnly = true)
    public List<IntegracionGrupoAcademico> listarIntegracionesProfesor(
            Long perfilUsuarioId,
            Long institucionId) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                perfilUsuarioId,
                institucionId
        );

        if (perfil.getRol() != RolUsuario.PROFESOR) {
            throw new IllegalStateException(
                    "El perfil seleccionado no corresponde a un Profesor.");
        }

        List<AsignacionDocente> asignaciones =
                asignacionDocenteRepository
                        .findByProfesorPerfilUsuarioInstitucionId(institucionId);

        Map<Long, IntegracionGrupoAcademico> integraciones =
                new LinkedHashMap<>();

        for (AsignacionDocente asignacion : asignaciones) {

            if (asignacion.getEstado() != EstadoAsignacionDocente.ACTIVA) {
                continue;
            }

            if (asignacion.getProfesor() == null
                    || asignacion.getProfesor().getPerfilUsuario() == null
                    || !asignacion.getProfesor().getPerfilUsuario()
                            .getId().equals(perfilUsuarioId)) {
                continue;
            }

            if (asignacion.getGrupoAcademico() == null
                    || asignacion.getPeriodoLectivo() == null) {
                continue;
            }

            List<IntegracionGrupoAcademico> delGrupo =
                    integracionGrupoAcademicoRepository
                            .findByGrupoAcademicoIdAndInscripcionPeriodoLectivoIdAndEstado(
                                    asignacion.getGrupoAcademico().getId(),
                                    asignacion.getPeriodoLectivo().getId(),
                                    EstadoIntegracionGrupo.ACTIVA
                            );

            for (IntegracionGrupoAcademico integracion : delGrupo) {

                if (integracion.getInscripcion() == null
                        || integracion.getInscripcion().getAlumno() == null) {
                    continue;
                }

                if (!coincideVigencia(
                        asignacion.getFechaInicio(),
                        asignacion.getFechaFin(),
                        integracion.getFechaIngreso(),
                        integracion.getFechaEgreso())) {
                    continue;
                }

                if (perfil.getSede() != null
                        && (integracion.getGrupoAcademico().getSede() == null
                        || !perfil.getSede().getId().equals(
                                integracion.getGrupoAcademico().getSede().getId()))) {
                    continue;
                }

                integraciones.put(integracion.getId(), integracion);
            }
        }

        return new ArrayList<>(integraciones.values());
    }

    // =====================================================
    // LISTAR ALUMNOS HABILITADOS PARA EL PRECEPTOR
    // =====================================================

    @Transactional(readOnly = true)
    public List<IntegracionGrupoAcademico> listarIntegracionesPreceptor(
            Long perfilUsuarioId,
            Long institucionId) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                perfilUsuarioId,
                institucionId
        );

        if (perfil.getRol() != RolUsuario.PRECEPTOR) {
            throw new IllegalStateException(
                    "El perfil seleccionado no corresponde a un Preceptor.");
        }

        List<AsignacionPreceptor> asignaciones =
                asignacionPreceptorRepository
                        .findByPerfilUsuarioId(perfilUsuarioId);

        Map<Long, IntegracionGrupoAcademico> integraciones =
                new LinkedHashMap<>();

        for (AsignacionPreceptor asignacion : asignaciones) {

            if (asignacion.getEstado() != EstadoAsignacionPreceptor.ACTIVA) {
                continue;
            }

            if (asignacion.getGrupoAcademico() == null
                    || asignacion.getPeriodoLectivo() == null) {
                continue;
            }

            List<IntegracionGrupoAcademico> delGrupo =
                    integracionGrupoAcademicoRepository
                            .findByGrupoAcademicoIdAndInscripcionPeriodoLectivoIdAndEstado(
                                    asignacion.getGrupoAcademico().getId(),
                                    asignacion.getPeriodoLectivo().getId(),
                                    EstadoIntegracionGrupo.ACTIVA
                            );

            for (IntegracionGrupoAcademico integracion : delGrupo) {

                if (integracion.getInscripcion() == null
                        || integracion.getInscripcion().getAlumno() == null) {
                    continue;
                }

                if (!coincideVigencia(
                        asignacion.getFechaInicio(),
                        asignacion.getFechaFin(),
                        integracion.getFechaIngreso(),
                        integracion.getFechaEgreso())) {
                    continue;
                }

                integraciones.put(integracion.getId(), integracion);
            }
        }

        return new ArrayList<>(integraciones.values());
    }

    // =====================================================
    // LISTAR MIS REGISTROS DE SEGUIMIENTO
    // =====================================================

    @Transactional(readOnly = true)
    public List<RegistroSeguimiento> listarMisRegistros(
            Long perfilUsuarioId,
            Long institucionId) {

        obtenerPerfilAutorizado(perfilUsuarioId, institucionId);

        List<RegistroSeguimiento> registros =
                registroSeguimientoRepository
                        .findByPerfilUsuarioIdOrderByFechaRegistroDesc(
                                perfilUsuarioId
                        );

        return registros.stream()
                .filter(registro ->
                        registro.getIntegracionGrupoAcademico() != null
                        && registro.getIntegracionGrupoAcademico()
                                .getGrupoAcademico() != null
                        && registro.getIntegracionGrupoAcademico()
                                .getGrupoAcademico()
                                .getOfertaEducativa() != null
                        && registro.getIntegracionGrupoAcademico()
                                .getGrupoAcademico()
                                .getOfertaEducativa()
                                .getInstitucion() != null
                        && registro.getIntegracionGrupoAcademico()
                                .getGrupoAcademico()
                                .getOfertaEducativa()
                                .getInstitucion()
                                .getId().equals(institucionId))
                .toList();
    }

    // =====================================================
    // OBTENER PERFIL AUTORIZADO
    // =====================================================

    private PerfilUsuario obtenerPerfilAutorizado(
            Long perfilUsuarioId,
            Long institucionId) {

        if (perfilUsuarioId == null || institucionId == null) {
            throw new IllegalArgumentException(
                    "No se pudo determinar el perfil o la institución.");
        }

        PerfilUsuario perfil = perfilUsuarioRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil del usuario."));

        if (!perfil.isActivo()
                || perfil.getIdentidadUsuario() == null
                || perfil.getInstitucion() == null
                || !perfil.getInstitucion().isActiva()
                || !perfil.getInstitucion().getId().equals(institucionId)
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()) {

            throw new IllegalStateException(
                    "El perfil no está activo o no pertenece a la institución indicada.");
        }

        if (perfil.getRol() != RolUsuario.PROFESOR
                && perfil.getRol() != RolUsuario.PRECEPTOR) {

            throw new IllegalStateException(
                    "El perfil no tiene permisos para esta operación.");
        }

        return perfil;
    }

    // =====================================================
    // VALIDAR DATOS DEL REGISTRO
    // =====================================================

    private void validarDatos(
            Long integracionId,
            Long perfilUsuarioId,
            Long institucionId,
            DimensionSeguimiento dimension,
            TipoRegistroSeguimiento tipoRegistro,
            String descripcion,
            LocalDate fecha) {

        if (integracionId == null
                || perfilUsuarioId == null
                || institucionId == null) {

            throw new IllegalArgumentException(
                    "Faltan datos necesarios para registrar el seguimiento.");
        }

        if (dimension == null || tipoRegistro == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una dimensión y un tipo de registro.");
        }

        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException(
                    "La descripción del seguimiento es obligatoria.");
        }

        if (descripcion.trim().length() > 2000) {
            throw new IllegalArgumentException(
                    "La descripción no puede superar los 2000 caracteres.");
        }

        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha del seguimiento es obligatoria.");
        }
    }

    // =====================================================
    // VALIDAR INTEGRACIÓN DEL ALUMNO
    // =====================================================

    private void validarIntegracion(
            IntegracionGrupoAcademico integracion,
            Long institucionId,
            LocalDate fecha) {

        if (integracion.getEstado() != EstadoIntegracionGrupo.ACTIVA) {
            throw new IllegalStateException(
                    "La integración del alumno no se encuentra activa.");
        }

        if (integracion.getInscripcion() == null
                || integracion.getGrupoAcademico() == null) {

            throw new IllegalStateException(
                    "La integración no tiene una inscripción o grupo asociado.");
        }

        if (integracion.getInscripcion().getAlumno() == null
                || integracion.getInscripcion().getPeriodoLectivo() == null) {

            throw new IllegalStateException(
                    "La inscripción no tiene los datos académicos necesarios.");
        }

        if (integracion.getGrupoAcademico().getOfertaEducativa() == null
                || integracion.getGrupoAcademico()
                        .getOfertaEducativa().getInstitucion() == null
                || !integracion.getGrupoAcademico()
                        .getOfertaEducativa()
                        .getInstitucion()
                        .getId().equals(institucionId)) {

            throw new IllegalStateException(
                    "El grupo no pertenece a la institución del usuario.");
        }

        if (fecha.isBefore(integracion.getFechaIngreso())) {
            throw new IllegalArgumentException(
                    "La fecha del seguimiento es anterior al ingreso del alumno al grupo.");
        }

        if (integracion.getFechaEgreso() != null
                && fecha.isAfter(integracion.getFechaEgreso())) {

            throw new IllegalArgumentException(
                    "La fecha del seguimiento es posterior al egreso del alumno del grupo.");
        }
    }

    // =====================================================
    // VALIDAR ASIGNACIÓN DEL PROFESOR
    // =====================================================

    private void validarAsignacionProfesor(
            PerfilUsuario perfil,
            IntegracionGrupoAcademico integracion,
            Long institucionId,
            LocalDate fecha) {

        List<AsignacionDocente> asignaciones =
                asignacionDocenteRepository
                        .findByProfesorPerfilUsuarioInstitucionId(institucionId);

        boolean autorizado = asignaciones.stream().anyMatch(asignacion -> {

            if (asignacion.getEstado() != EstadoAsignacionDocente.ACTIVA) {
                return false;
            }

            if (asignacion.getProfesor() == null
                    || asignacion.getProfesor().getPerfilUsuario() == null
                    || !asignacion.getProfesor().getPerfilUsuario()
                            .getId().equals(perfil.getId())) {
                return false;
            }

            if (asignacion.getGrupoAcademico() == null
                    || !asignacion.getGrupoAcademico().getId()
                            .equals(integracion.getGrupoAcademico().getId())) {
                return false;
            }

            if (asignacion.getPeriodoLectivo() == null
                    || !asignacion.getPeriodoLectivo().getId()
                            .equals(integracion.getInscripcion()
                                    .getPeriodoLectivo().getId())) {
                return false;
            }

            return coincideVigencia(
                    asignacion.getFechaInicio(),
                    asignacion.getFechaFin(),
                    fecha,
                    fecha
            );
        });

        if (!autorizado) {
            throw new IllegalStateException(
                    "El profesor no tiene una asignación docente activa "
                    + "para este grupo y período en la fecha indicada.");
        }

        if (perfil.getSede() != null
                && (integracion.getGrupoAcademico().getSede() == null
                || !perfil.getSede().getId().equals(
                        integracion.getGrupoAcademico().getSede().getId()))) {

            throw new IllegalStateException(
                    "El grupo no pertenece a la sede asignada al profesor.");
        }
    }

    // =====================================================
    // VALIDAR ASIGNACIÓN DEL PRECEPTOR
    // =====================================================

    private void validarAsignacionPreceptor(
            PerfilUsuario perfil,
            IntegracionGrupoAcademico integracion,
            LocalDate fecha) {

        List<AsignacionPreceptor> asignaciones =
                asignacionPreceptorRepository
                        .findByPerfilUsuarioId(perfil.getId());

        boolean autorizado = asignaciones.stream().anyMatch(asignacion -> {

            if (asignacion.getEstado() != EstadoAsignacionPreceptor.ACTIVA) {
                return false;
            }

            if (asignacion.getGrupoAcademico() == null
                    || !asignacion.getGrupoAcademico().getId()
                            .equals(integracion.getGrupoAcademico().getId())) {
                return false;
            }

            if (asignacion.getPeriodoLectivo() == null
                    || !asignacion.getPeriodoLectivo().getId()
                            .equals(integracion.getInscripcion()
                                    .getPeriodoLectivo().getId())) {
                return false;
            }

            return coincideVigencia(
                    asignacion.getFechaInicio(),
                    asignacion.getFechaFin(),
                    fecha,
                    fecha
            );
        });

        if (!autorizado) {
            throw new IllegalStateException(
                    "El preceptor no tiene una asignación activa "
                    + "para este grupo y período en la fecha indicada.");
        }
    }

    // =====================================================
    // VALIDAR SUPERPOSICIÓN DE FECHAS
    // =====================================================

    private boolean coincideVigencia(
            LocalDate fechaInicioAsignacion,
            LocalDate fechaFinAsignacion,
            LocalDate fechaInicioIntegracion,
            LocalDate fechaFinIntegracion) {

        if (fechaInicioAsignacion == null || fechaInicioIntegracion == null) {
            return false;
        }

        boolean terminaAntes =
                fechaFinAsignacion != null
                && fechaFinAsignacion.isBefore(fechaInicioIntegracion);

        boolean empiezaDespues =
                fechaFinIntegracion != null
                && fechaInicioAsignacion.isAfter(fechaFinIntegracion);

        return !terminaAntes && !empiezaDespues;
    }
}

