
package ar.codigomariano.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.AsignacionDocente;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionDocente;
import ar.codigomariano.ejemplo1.domain.EstadoPeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.EstadoPlanEstudio;
import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.MateriaPlanEstudio;
import ar.codigomariano.ejemplo1.domain.PeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.Profesor;

import ar.codigomariano.repository.AsignacionDocenteRepository;
import ar.codigomariano.repository.GrupoAcademicoRepository;
import ar.codigomariano.repository.MateriaPlanEstudioRepository;
import ar.codigomariano.repository.PeriodoLectivoRepository;
import ar.codigomariano.repository.ProfesorRepository;

@Service
@Transactional
public class AsignacionDocenteService {

    private final AsignacionDocenteRepository asignacionRepository;
    private final ProfesorRepository profesorRepository;
    private final MateriaPlanEstudioRepository materiaPlanRepository;
    private final GrupoAcademicoRepository grupoRepository;
    private final PeriodoLectivoRepository periodoRepository;

    public AsignacionDocenteService(
            AsignacionDocenteRepository asignacionRepository,
            ProfesorRepository profesorRepository,
            MateriaPlanEstudioRepository materiaPlanRepository,
            GrupoAcademicoRepository grupoRepository,
            PeriodoLectivoRepository periodoRepository) {

        this.asignacionRepository = asignacionRepository;
        this.profesorRepository = profesorRepository;
        this.materiaPlanRepository = materiaPlanRepository;
        this.grupoRepository = grupoRepository;
        this.periodoRepository = periodoRepository;
    }

    // =====================================================
    // REGISTRAR ASIGNACIÓN DOCENTE
    // =====================================================

    public AsignacionDocente registrar(
            Long profesorId,
            Long materiaPlanEstudioId,
            Long grupoAcademicoId,
            Long periodoLectivoId,
            LocalDate fechaInicio,
            Long institucionId) {

        validarInstitucionId(institucionId);

        Profesor profesor = profesorRepository.findById(profesorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el profesor."));

        validarProfesor(profesor, institucionId);

        MateriaPlanEstudio materiaPlan =
                materiaPlanRepository.findByIdAndPlanEstudioOfertaEducativaInstitucionId(
                        materiaPlanEstudioId,
                        institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La materia del plan no pertenece a esta institución."));

        GrupoAcademico grupo = grupoRepository.findById(grupoAcademicoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el grupo académico."));

        PeriodoLectivo periodo = periodoRepository.findById(periodoLectivoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el período lectivo."));

        validarMateriaPlan(materiaPlan);

        validarGrupo(grupo, institucionId);

        validarPeriodo(periodo, institucionId);

        validarCoherenciaAcademica(
                materiaPlan,
                grupo,
                periodo);

        validarFechaInicio(
                fechaInicio,
                periodo,
                materiaPlan);

        validarSedeProfesor(profesor, grupo);

        boolean existe = asignacionRepository
                .existsByProfesorIdAndMateriaPlanEstudioIdAndGrupoAcademicoIdAndPeriodoLectivoIdAndEstadoNot(
                        profesorId,
                        materiaPlanEstudioId,
                        grupoAcademicoId,
                        periodoLectivoId,
                        EstadoAsignacionDocente.CANCELADA
                );

        if (existe) {
            throw new IllegalArgumentException(
                    "Ya existe una asignación de este profesor para la misma materia, grupo y período lectivo.");
        }

        AsignacionDocente asignacion = new AsignacionDocente(
                profesor,
                materiaPlan,
                grupo,
                periodo,
                fechaInicio);

        asignacion.setEstado(EstadoAsignacionDocente.PLANIFICADA);

        return asignacionRepository.save(asignacion);
    }

    // =====================================================
    // LISTAR ASIGNACIONES POR INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<AsignacionDocente> listarPorInstitucion(
            Long institucionId) {

        validarInstitucionId(institucionId);

        return asignacionRepository
                .findByProfesorPerfilUsuarioInstitucionId(institucionId);
    }

    // =====================================================
    // LISTAR ASIGNACIONES DE UN PROFESOR
    // =====================================================

    @Transactional(readOnly = true)
    public List<AsignacionDocente> listarPorProfesor(
            Long profesorId,
            Long institucionId) {

        validarInstitucionId(institucionId);

        Profesor profesor = profesorRepository.findById(profesorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el profesor."));

        validarProfesor(profesor, institucionId);

        return asignacionRepository.findByProfesorId(profesorId);
    }

    // =====================================================
    // OBTENER ASIGNACIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public AsignacionDocente obtener(
            Long asignacionId,
            Long institucionId) {

        validarInstitucionId(institucionId);

        if (asignacionId == null) {
            throw new IllegalArgumentException(
                    "El identificador de la asignación es obligatorio.");
        }

        AsignacionDocente asignacion =
                asignacionRepository.findById(asignacionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la asignación docente."));

        validarProfesor(
                asignacion.getProfesor(),
                institucionId);

        return asignacion;
    }

    // =====================================================
    // CAMBIAR ESTADO
    // =====================================================

    public AsignacionDocente cambiarEstado(
            Long asignacionId,
            EstadoAsignacionDocente nuevoEstado,
            LocalDate fechaFin,
            Long institucionId) {

        AsignacionDocente asignacion =
                obtener(asignacionId, institucionId);

        if (nuevoEstado == null) {
            throw new IllegalArgumentException(
                    "El nuevo estado es obligatorio.");
        }

        EstadoAsignacionDocente actual = asignacion.getEstado();

        boolean transicionPermitida =
                (actual == EstadoAsignacionDocente.PLANIFICADA
                        && (nuevoEstado == EstadoAsignacionDocente.ACTIVA
                        || nuevoEstado == EstadoAsignacionDocente.CANCELADA))
                || (actual == EstadoAsignacionDocente.ACTIVA
                        && (nuevoEstado == EstadoAsignacionDocente.FINALIZADA
                        || nuevoEstado == EstadoAsignacionDocente.CANCELADA));

        if (!transicionPermitida) {
            throw new IllegalArgumentException(
                    "No está permitida la transición de "
                    + actual + " a " + nuevoEstado + ".");
        }

        if (nuevoEstado == EstadoAsignacionDocente.FINALIZADA) {

            if (fechaFin == null) {
                throw new IllegalArgumentException(
                        "Para finalizar la asignación debe indicar la fecha de finalización.");
            }

            if (fechaFin.isBefore(asignacion.getFechaInicio())
                    || fechaFin.isAfter(
                            asignacion.getPeriodoLectivo().getFechaFin())) {

                throw new IllegalArgumentException(
                        "La fecha de finalización debe estar dentro de la vigencia de la asignación y del período lectivo.");
            }

            asignacion.setFechaFin(fechaFin);
        }

        if (nuevoEstado == EstadoAsignacionDocente.CANCELADA
                && fechaFin != null) {

            if (fechaFin.isBefore(asignacion.getFechaInicio())) {
                throw new IllegalArgumentException(
                        "La fecha de cancelación no puede ser anterior al inicio.");
            }

            asignacion.setFechaFin(fechaFin);
        }

        asignacion.setEstado(nuevoEstado);

        return asignacionRepository.save(asignacion);
    }

    // =====================================================
    // VALIDAR PROFESOR
    // =====================================================

    private void validarProfesor(
            Profesor profesor,
            Long institucionId) {

        if (profesor == null
                || profesor.getPerfilUsuario() == null) {

            throw new IllegalArgumentException(
                    "El profesor no tiene un perfil de usuario válido.");
        }

        PerfilUsuario perfil = profesor.getPerfilUsuario();

        if (!perfil.isActivo()
                || perfil.getIdentidadUsuario() == null
                || perfil.getInstitucion() == null
                || !perfil.getInstitucion().isActiva()
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()
                || !institucionId.equals(
                        perfil.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "El profesor no está activo o no pertenece a esta institución.");
        }
    }

    // =====================================================
    // VALIDAR MATERIA DEL PLAN
    // =====================================================

    private void validarMateriaPlan(
            MateriaPlanEstudio materiaPlan) {

        if (!materiaPlan.isActiva()) {
            throw new IllegalArgumentException(
                    "La materia del plan de estudios está inactiva.");
        }

        if (materiaPlan.getPlanEstudio() == null
                || materiaPlan.getPlanEstudio().getOfertaEducativa() == null) {

            throw new IllegalArgumentException(
                    "La materia no tiene un plan de estudios válido.");
        }

        if (materiaPlan.getPlanEstudio().getEstado()
                != EstadoPlanEstudio.VIGENTE) {

            throw new IllegalArgumentException(
                    "Solo se pueden asignar materias de planes de estudio vigentes.");
        }

        if (materiaPlan.getMateria() == null
                || !materiaPlan.getMateria().isActiva()) {

            throw new IllegalArgumentException(
                    "La materia está inactiva.");
        }
    }

    // =====================================================
    // VALIDAR GRUPO ACADÉMICO
    // =====================================================

    private void validarGrupo(
            GrupoAcademico grupo,
            Long institucionId) {

        if (!grupo.isActivo()
                || grupo.getOfertaEducativa() == null
                || grupo.getOfertaEducativa().getInstitucion() == null
                || !grupo.getOfertaEducativa().getInstitucion()
                        .getId().equals(institucionId)) {

            throw new IllegalArgumentException(
                    "El grupo no está activo o no pertenece a esta institución.");
        }

        if (grupo.getSede() != null
                && (!grupo.getSede().isActiva()
                || !grupo.getSede().getInstitucion().getId()
                        .equals(institucionId))) {

            throw new IllegalArgumentException(
                    "La sede del grupo no está activa o no pertenece a esta institución.");
        }
    }

    // =====================================================
    // VALIDAR PERÍODO LECTIVO
    // =====================================================

    private void validarPeriodo(
            PeriodoLectivo periodo,
            Long institucionId) {

        if (periodo.getOfertaEducativa() == null
                || periodo.getOfertaEducativa().getInstitucion() == null
                || !periodo.getOfertaEducativa().getInstitucion()
                        .getId().equals(institucionId)) {

            throw new IllegalArgumentException(
                    "El período lectivo no pertenece a esta institución.");
        }

        if (periodo.getEstado() != EstadoPeriodoLectivo.PLANIFICADO
                && periodo.getEstado() != EstadoPeriodoLectivo.EN_CURSO) {

            throw new IllegalArgumentException(
                    "El período lectivo no permite nuevas asignaciones.");
        }
    }

    // =====================================================
    // VALIDAR COHERENCIA ACADÉMICA
    // =====================================================

    private void validarCoherenciaAcademica(
            MateriaPlanEstudio materiaPlan,
            GrupoAcademico grupo,
            PeriodoLectivo periodo) {

        Long ofertaMateria = materiaPlan.getPlanEstudio()
                .getOfertaEducativa().getId();

        Long ofertaGrupo = grupo.getOfertaEducativa().getId();

        Long ofertaPeriodo = periodo.getOfertaEducativa().getId();

        if (!ofertaMateria.equals(ofertaGrupo)
                || !ofertaMateria.equals(ofertaPeriodo)) {

            throw new IllegalArgumentException(
                    "La materia, el grupo y el período deben pertenecer a la misma oferta educativa.");
        }
    }

    // =====================================================
    // VALIDAR FECHA DE INICIO
    // =====================================================

    private void validarFechaInicio(
            LocalDate fechaInicio,
            PeriodoLectivo periodo,
            MateriaPlanEstudio materiaPlan) {

        if (fechaInicio == null) {
            throw new IllegalArgumentException(
                    "La fecha de inicio es obligatoria.");
        }

        if (fechaInicio.isBefore(periodo.getFechaInicio())
                || fechaInicio.isAfter(periodo.getFechaFin())) {

            throw new IllegalArgumentException(
                    "La fecha de inicio debe estar dentro del período lectivo.");
        }

        LocalDate vigenciaDesde =
                materiaPlan.getPlanEstudio().getFechaVigenciaDesde();

        LocalDate vigenciaHasta =
                materiaPlan.getPlanEstudio().getFechaVigenciaHasta();

        if (vigenciaDesde != null
                && fechaInicio.isBefore(vigenciaDesde)) {

            throw new IllegalArgumentException(
                    "La fecha de inicio es anterior a la vigencia del plan de estudios.");
        }

        if (vigenciaHasta != null
                && fechaInicio.isAfter(vigenciaHasta)) {

            throw new IllegalArgumentException(
                    "La fecha de inicio es posterior a la vigencia del plan de estudios.");
        }
    }

    // =====================================================
    // VALIDAR SEDE DEL PROFESOR
    // =====================================================

    private void validarSedeProfesor(
            Profesor profesor,
            GrupoAcademico grupo) {

        if (profesor.getPerfilUsuario().getSede() != null) {

            if (grupo.getSede() == null
                    || !profesor.getPerfilUsuario().getSede()
                            .getId().equals(grupo.getSede().getId())) {

                throw new IllegalArgumentException(
                        "El profesor solo puede recibir asignaciones en su sede.");
            }
        }
    }

    // =====================================================
    // VALIDAR INSTITUCIÓN
    // =====================================================

    private void validarInstitucionId(Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "No se pudo determinar la institución del perfil activo.");
        }
    }
}
