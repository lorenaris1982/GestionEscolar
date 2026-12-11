
package ar.codigomariano.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.ejemplo1.domain.EstadoInscripcion;
import ar.codigomariano.ejemplo1.domain.EstadoPeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.EstadoPlanEstudio;
import ar.codigomariano.ejemplo1.domain.Inscripcion;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.PeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.PlanEstudio;
import ar.codigomariano.repository.AlumnoRepository;
import ar.codigomariano.repository.InscripcionRepository;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.OfertaEducativaRepository;
import ar.codigomariano.repository.PeriodoLectivoRepository;
import ar.codigomariano.repository.PlanEstudioRepository;

@Service
public class InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final AlumnoRepository alumnoRepository;
    private final OfertaEducativaRepository ofertaRepository;
    private final PeriodoLectivoRepository periodoRepository;
    private final PlanEstudioRepository planRepository;
    private final InstitucionRepository institucionRepository;

    public InscripcionService(
            InscripcionRepository inscripcionRepository,
            AlumnoRepository alumnoRepository,
            OfertaEducativaRepository ofertaRepository,
            PeriodoLectivoRepository periodoRepository,
            PlanEstudioRepository planRepository,
            InstitucionRepository institucionRepository) {

        this.inscripcionRepository = inscripcionRepository;
        this.alumnoRepository = alumnoRepository;
        this.ofertaRepository = ofertaRepository;
        this.periodoRepository = periodoRepository;
        this.planRepository = planRepository;
        this.institucionRepository = institucionRepository;
    }

    // =====================================================
    // LISTAR INSCRIPCIONES DE UNA INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<Inscripcion> listarPorInstitucion(Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        return inscripcionRepository
                .findByAlumnoPerfilUsuarioInstitucionIdOrderByFechaInscripcionDesc(
                        institucionId);
    }

    // =====================================================
    // LISTAR INSCRIPCIONES DE UN ALUMNO
    // =====================================================

    @Transactional(readOnly = true)
    public List<Inscripcion> listarPorAlumno(
            Long alumnoId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        Alumno alumno = obtenerAlumnoDeInstitucion(
                alumnoId, institucionId);

        return inscripcionRepository
                .findByAlumnoIdOrderByFechaInscripcionDesc(
                        alumno.getId());
    }

    // =====================================================
    // OBTENER INSCRIPCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public Inscripcion obtenerInscripcion(
            Long inscripcionId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        if (inscripcionId == null) {
            throw new IllegalArgumentException(
                    "La inscripción es obligatoria.");
        }

        return inscripcionRepository
                .findByIdAndAlumnoPerfilUsuarioInstitucionId(
                        inscripcionId, institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La inscripción no existe o no pertenece a tu institución."));
    }

    // =====================================================
    // REGISTRAR INSCRIPCIÓN
    // =====================================================

    @Transactional
    public Inscripcion registrarInscripcion(
            Long alumnoId,
            Long ofertaEducativaId,
            Long planEstudioId,
            Long periodoLectivoId,
            LocalDate fechaInscripcion,
            String observaciones,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        validarFechaInscripcion(fechaInscripcion);

        Alumno alumno = obtenerAlumnoDeInstitucion(
                alumnoId, institucionId);

        OfertaEducativa oferta = obtenerOfertaValida(
                ofertaEducativaId, institucionId);

        PeriodoLectivo periodo = obtenerPeriodoValido(
                periodoLectivoId,
                oferta,
                institucionId);

        PlanEstudio plan = null;

        if (planEstudioId != null) {
            plan = obtenerPlanValido(
                    planEstudioId,
                    oferta,
                    institucionId);
        }

        validarInscripcionDuplicada(
                alumno.getId(),
                oferta.getId(),
                periodo.getId(),
                null);

        Inscripcion inscripcion = new Inscripcion(
                alumno,
                oferta,
                plan,
                periodo,
                fechaInscripcion);

        inscripcion.setEstado(EstadoInscripcion.PENDIENTE);
        inscripcion.setObservaciones(observaciones);

        return inscripcionRepository.save(inscripcion);
    }

    // =====================================================
    // CAMBIAR ESTADO DE INSCRIPCIÓN
    // =====================================================

    @Transactional
    public void cambiarEstado(
            Long inscripcionId,
            EstadoInscripcion nuevoEstado,
            Long institucionId) {

        if (nuevoEstado == null) {
            throw new IllegalArgumentException(
                    "El nuevo estado es obligatorio.");
        }

        Inscripcion inscripcion = obtenerInscripcion(
                inscripcionId, institucionId);

        if (inscripcion.getEstado() == nuevoEstado) {
            throw new IllegalArgumentException(
                    "La inscripción ya se encuentra en ese estado.");
        }

        if (inscripcion.getEstado() == EstadoInscripcion.FINALIZADA
                || inscripcion.getEstado() == EstadoInscripcion.CANCELADA
                || inscripcion.getEstado() == EstadoInscripcion.ANULADA) {

            throw new IllegalArgumentException(
                    "No se puede modificar una inscripción finalizada, cancelada o anulada.");
        }

        if (nuevoEstado == EstadoInscripcion.ACTIVA) {

            validarInscripcionDuplicada(
                    inscripcion.getAlumno().getId(),
                    inscripcion.getOfertaEducativa().getId(),
                    inscripcion.getPeriodoLectivo().getId(),
                    inscripcion.getId());

            inscripcion.setFechaIngreso(LocalDate.now());
        }

        if (nuevoEstado == EstadoInscripcion.FINALIZADA) {
            inscripcion.setFechaEgreso(LocalDate.now());
        }

        if (nuevoEstado == EstadoInscripcion.CANCELADA
                || nuevoEstado == EstadoInscripcion.ANULADA) {

            inscripcion.setFechaEgreso(LocalDate.now());
        }

        inscripcion.setEstado(nuevoEstado);

        inscripcionRepository.save(inscripcion);
    }

    // =====================================================
    // VALIDAR INSCRIPCIÓN DUPLICADA
    // =====================================================

    private void validarInscripcionDuplicada(
            Long alumnoId,
            Long ofertaEducativaId,
            Long periodoLectivoId,
            Long inscripcionActualId) {

        List<Inscripcion> pendientes = inscripcionRepository
                .findByAlumnoIdAndEstado(
                        alumnoId,
                        EstadoInscripcion.PENDIENTE);

        List<Inscripcion> activas = inscripcionRepository
                .findByAlumnoIdAndEstado(
                        alumnoId,
                        EstadoInscripcion.ACTIVA);

        boolean duplicada = java.util.stream.Stream
                .concat(pendientes.stream(), activas.stream())
                .anyMatch(inscripcion ->

                        (inscripcionActualId == null
                                || !inscripcionActualId.equals(
                                        inscripcion.getId()))

                        && inscripcion.getOfertaEducativa() != null
                        && ofertaEducativaId.equals(
                                inscripcion.getOfertaEducativa().getId())

                        && inscripcion.getPeriodoLectivo() != null
                        && periodoLectivoId.equals(
                                inscripcion.getPeriodoLectivo().getId())
                );

        if (duplicada) {
            throw new IllegalArgumentException(
                    "El alumno ya tiene una inscripción pendiente o activa para esta oferta y período lectivo.");
        }
    }

    // =====================================================
    // OBTENER ALUMNO DE LA INSTITUCIÓN
    // =====================================================

    private Alumno obtenerAlumnoDeInstitucion(
            Long alumnoId,
            Long institucionId) {

        if (alumnoId == null) {
            throw new IllegalArgumentException(
                    "El alumno es obligatorio.");
        }

        Alumno alumno = alumnoRepository.findById(alumnoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El alumno no existe."));

        PerfilUsuario perfil = alumno.getPerfilUsuario();

        if (perfil == null
                || !perfil.isActivo()
                || perfil.getIdentidadUsuario() == null
                || perfil.getInstitucion() == null
                || !institucionId.equals(
                        perfil.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "El alumno no pertenece a tu institución o su perfil está inactivo.");
        }

        if (perfil.getRol()
                != ar.codigomariano.ejemplo1.domain.RolUsuario.ALUMNO) {

            throw new IllegalArgumentException(
                    "El perfil seleccionado no corresponde a un alumno.");
        }

        return alumno;
    }

    // =====================================================
    // OBTENER OFERTA EDUCATIVA VÁLIDA
    // =====================================================

    private OfertaEducativa obtenerOfertaValida(
            Long ofertaEducativaId,
            Long institucionId) {

        if (ofertaEducativaId == null) {
            throw new IllegalArgumentException(
                    "La oferta educativa es obligatoria.");
        }

        OfertaEducativa oferta = ofertaRepository
                .findById(ofertaEducativaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La oferta educativa no existe."));

        if (oferta.getInstitucion() == null
                || !institucionId.equals(
                        oferta.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La oferta educativa no pertenece a tu institución.");
        }

        if (!oferta.isActiva()) {
            throw new IllegalArgumentException(
                    "La oferta educativa se encuentra inactiva.");
        }

        if (oferta.getSede() != null
                && (!oferta.getSede().isActiva()
                || oferta.getSede().getInstitucion() == null
                || !institucionId.equals(
                        oferta.getSede().getInstitucion().getId()))) {

            throw new IllegalArgumentException(
                    "La sede de la oferta educativa no está disponible.");
        }

        return oferta;
    }

    // =====================================================
    // OBTENER PERÍODO LECTIVO VÁLIDO
    // =====================================================

    private PeriodoLectivo obtenerPeriodoValido(
            Long periodoId,
            OfertaEducativa oferta,
            Long institucionId) {

        if (periodoId == null) {
            throw new IllegalArgumentException(
                    "El período lectivo es obligatorio.");
        }

        PeriodoLectivo periodo = periodoRepository.findById(periodoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El período lectivo no existe."));

        if (periodo.getOfertaEducativa() == null
                || !oferta.getId().equals(
                        periodo.getOfertaEducativa().getId())) {

            throw new IllegalArgumentException(
                    "El período lectivo no corresponde a la oferta educativa seleccionada.");
        }

        if (periodo.getEstado() == EstadoPeriodoLectivo.FINALIZADO
                || periodo.getEstado() == EstadoPeriodoLectivo.CANCELADO) {

            throw new IllegalArgumentException(
                    "No se pueden registrar inscripciones en un período finalizado o cancelado.");
        }

        return periodo;
    }

    // =====================================================
    // OBTENER PLAN DE ESTUDIOS VÁLIDO
    // =====================================================

    private PlanEstudio obtenerPlanValido(
            Long planId,
            OfertaEducativa oferta,
            Long institucionId) {

        PlanEstudio plan = planRepository
                .findByIdAndOfertaEducativaInstitucionId(
                        planId, institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El plan de estudios no existe o no pertenece a tu institución."));

        if (!oferta.getId().equals(
                plan.getOfertaEducativa().getId())) {

            throw new IllegalArgumentException(
                    "El plan de estudios no corresponde a la oferta educativa seleccionada.");
        }

        if (plan.getEstado() == EstadoPlanEstudio.HISTORICO) {
            throw new IllegalArgumentException(
                    "No se puede utilizar un plan de estudios histórico.");
        }

        return plan;
    }

    // =====================================================
    // OBTENER INSTITUCIÓN ACTIVA
    // =====================================================

    private Institucion obtenerInstitucionActiva(
            Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "La institución es obligatoria.");
        }

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La institución no existe."));

        if (!institucion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución se encuentra inactiva.");
        }

        if (institucion.getOrganizacion() == null
                || !institucion.getOrganizacion().isActiva()) {

            throw new IllegalArgumentException(
                    "La organización de la institución está inactiva.");
        }

        return institucion;
    }

    // =====================================================
    // VALIDAR FECHA DE INSCRIPCIÓN
    // =====================================================

    private void validarFechaInscripcion(LocalDate fecha) {

        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha de inscripción es obligatoria.");
        }
    }
}
