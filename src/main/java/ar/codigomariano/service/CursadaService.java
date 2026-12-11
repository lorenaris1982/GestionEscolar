
package ar.codigomariano.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Cursada;
import ar.codigomariano.ejemplo1.domain.EstadoCursada;
import ar.codigomariano.ejemplo1.domain.EstadoInscripcion;
import ar.codigomariano.ejemplo1.domain.EstadoPeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.Inscripcion;
import ar.codigomariano.ejemplo1.domain.IntegracionGrupoAcademico;
import ar.codigomariano.ejemplo1.domain.MateriaPlanEstudio;
import ar.codigomariano.ejemplo1.domain.PeriodoLectivo;
import ar.codigomariano.repository.CursadaRepository;
import ar.codigomariano.repository.GrupoAcademicoRepository;
import ar.codigomariano.repository.IntegracionGrupoAcademicoRepository;
import ar.codigomariano.repository.MateriaPlanEstudioRepository;

@Service
public class CursadaService {

    private final CursadaRepository cursadaRepository;
    private final GrupoAcademicoRepository grupoRepository;
    private final MateriaPlanEstudioRepository materiaPlanRepository;
    private final IntegracionGrupoAcademicoRepository integracionRepository;
    private final InscripcionService inscripcionService;

    public CursadaService(
            CursadaRepository cursadaRepository,
            GrupoAcademicoRepository grupoRepository,
            MateriaPlanEstudioRepository materiaPlanRepository,
            IntegracionGrupoAcademicoRepository integracionRepository,
            InscripcionService inscripcionService) {

        this.cursadaRepository = cursadaRepository;
        this.grupoRepository = grupoRepository;
        this.materiaPlanRepository = materiaPlanRepository;
        this.integracionRepository = integracionRepository;
        this.inscripcionService = inscripcionService;
    }

    // =====================================================
    // LISTAR CURSADAS DE UNA INSCRIPCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<Cursada> listarPorInscripcion(
            Long inscripcionId,
            Long institucionId) {

        Inscripcion inscripcion = inscripcionService.obtenerInscripcion(
                inscripcionId, institucionId);

        return cursadaRepository.findByInscripcionId(
                inscripcion.getId());
    }

    // =====================================================
    // LISTAR CURSADAS DE UN ALUMNO
    // =====================================================

    @Transactional(readOnly = true)
    public List<Cursada> listarPorAlumno(
            Long alumnoId,
            Long institucionId) {

        if (alumnoId == null) {
            throw new IllegalArgumentException(
                    "El alumno es obligatorio.");
        }

        return cursadaRepository
                .findByInscripcionAlumnoPerfilUsuarioInstitucionId(
                        institucionId)
                .stream()
                .filter(cursada ->
                        cursada.getInscripcion()
                                .getAlumno()
                                .getId()
                                .equals(alumnoId))
                .toList();
    }

    // =====================================================
    // LISTAR CURSADAS DE UNA INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<Cursada> listarPorInstitucion(
            Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "La institución es obligatoria.");
        }

        return cursadaRepository
                .findByInscripcionAlumnoPerfilUsuarioInstitucionId(
                        institucionId);
    }

    // =====================================================
    // OBTENER CURSADA DE UNA INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public Cursada obtenerCursada(
            Long cursadaId,
            Long institucionId) {

        if (cursadaId == null) {
            throw new IllegalArgumentException(
                    "La cursada es obligatoria.");
        }

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "La institución es obligatoria.");
        }

        Cursada cursada = cursadaRepository.findById(cursadaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La cursada no existe."));

        if (cursada.getInscripcion() == null
                || cursada.getInscripcion().getAlumno() == null
                || cursada.getInscripcion().getAlumno()
                        .getPerfilUsuario() == null
                || cursada.getInscripcion().getAlumno()
                        .getPerfilUsuario().getInstitucion() == null
                || !institucionId.equals(
                        cursada.getInscripcion().getAlumno()
                                .getPerfilUsuario()
                                .getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La cursada no pertenece a tu institución.");
        }

        return cursada;
    }

    // =====================================================
    // REGISTRAR CURSADA
    // =====================================================

    @Transactional
    public Cursada registrarCursada(
            Long inscripcionId,
            Long materiaPlanEstudioId,
            Long grupoAcademicoId,
            LocalDate fechaInicio,
            Long institucionId) {

        // 1. Obtener inscripción dentro de la institución.

        Inscripcion inscripcion = inscripcionService.obtenerInscripcion(
                inscripcionId, institucionId);

        // 2. Validar estado de inscripción.

        if (inscripcion.getEstado() != EstadoInscripcion.ACTIVA) {
            throw new IllegalArgumentException(
                    "Solo se pueden registrar cursadas para inscripciones activas.");
        }

        // 3. Validar fecha de inicio.

        if (fechaInicio == null) {
            throw new IllegalArgumentException(
                    "La fecha de inicio de la cursada es obligatoria.");
        }

        PeriodoLectivo periodo = inscripcion.getPeriodoLectivo();

        validarFechaEnPeriodo(fechaInicio, periodo);

        if (inscripcion.getFechaIngreso() != null
                && fechaInicio.isBefore(inscripcion.getFechaIngreso())) {

            throw new IllegalArgumentException(
                    "La fecha de inicio de la cursada no puede ser anterior al ingreso del alumno.");
        }

        if (inscripcion.getFechaEgreso() != null
                && fechaInicio.isAfter(inscripcion.getFechaEgreso())) {

            throw new IllegalArgumentException(
                    "La fecha de inicio de la cursada no puede ser posterior al egreso del alumno.");
        }

        // 4. Validar plan de estudios de la inscripción.

        if (inscripcion.getPlanEstudio() == null) {
            throw new IllegalArgumentException(
                    "La inscripción no tiene un plan de estudios asignado.");
        }

        if (materiaPlanEstudioId == null) {
            throw new IllegalArgumentException(
                    "La materia del plan de estudios es obligatoria.");
        }

        MateriaPlanEstudio materiaPlan = materiaPlanRepository
                .findByIdAndPlanEstudioOfertaEducativaInstitucionId(
                        materiaPlanEstudioId, institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La materia del plan no existe o no pertenece a tu institución."));

        if (!inscripcion.getPlanEstudio().getId().equals(
                materiaPlan.getPlanEstudio().getId())) {

            throw new IllegalArgumentException(
                    "La materia seleccionada no pertenece al plan de estudios de la inscripción.");
        }

        if (!materiaPlan.isActiva()) {
            throw new IllegalArgumentException(
                    "La materia del plan de estudios se encuentra inactiva.");
        }

        if (!materiaPlan.getMateria().isActiva()) {
            throw new IllegalArgumentException(
                    "La materia se encuentra inactiva.");
        }

        // 5. Validar grupo académico.

        if (grupoAcademicoId == null) {
            throw new IllegalArgumentException(
                    "El grupo académico es obligatorio.");
        }

        GrupoAcademico grupo = grupoRepository.findById(grupoAcademicoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El grupo académico no existe."));

        if (!grupo.isActivo()) {
            throw new IllegalArgumentException(
                    "El grupo académico se encuentra inactivo.");
        }

        if (grupo.getOfertaEducativa() == null
                || !inscripcion.getOfertaEducativa().getId().equals(
                        grupo.getOfertaEducativa().getId())) {

            throw new IllegalArgumentException(
                    "El grupo académico no pertenece a la oferta educativa de la inscripción.");
        }

        // 6. Validar que la integración del alumno corresponda
        // al grupo y a la fecha de inicio de la cursada.

        validarIntegracion(
                inscripcion.getId(),
                grupo.getId(),
                fechaInicio);

        // 7. Evitar cursadas duplicadas.

        boolean duplicada = cursadaRepository
                .existsByInscripcionIdAndMateriaPlanEstudioIdAndPeriodoLectivoId(
                        inscripcion.getId(),
                        materiaPlan.getId(),
                        periodo.getId());

        if (duplicada) {
            throw new IllegalArgumentException(
                    "El alumno ya tiene una cursada registrada para esta materia y período lectivo.");
        }

        // 8. Crear cursada.

        Cursada cursada = new Cursada(
                inscripcion,
                materiaPlan,
                grupo,
                periodo,
                fechaInicio);

        cursada.setEstado(EstadoCursada.PENDIENTE);

        return cursadaRepository.save(cursada);
    }

    // =====================================================
    // VALIDAR PERÍODO LECTIVO
    // =====================================================

    private void validarFechaEnPeriodo(
            LocalDate fecha,
            PeriodoLectivo periodo) {

        if (periodo == null) {
            throw new IllegalArgumentException(
                    "La inscripción no tiene un período lectivo asignado.");
        }

        if (periodo.getEstado() == EstadoPeriodoLectivo.FINALIZADO
                || periodo.getEstado() == EstadoPeriodoLectivo.CANCELADO) {

            throw new IllegalArgumentException(
                    "No se pueden registrar cursadas en un período finalizado o cancelado.");
        }

        if (fecha.isBefore(periodo.getFechaInicio())
                || fecha.isAfter(periodo.getFechaFin())) {

            throw new IllegalArgumentException(
                    "La fecha de inicio de la cursada debe estar dentro del período lectivo.");
        }
    }

    // =====================================================
    // VALIDAR INTEGRACIÓN AL GRUPO
    // =====================================================

    private void validarIntegracion(
            Long inscripcionId,
            Long grupoId,
            LocalDate fechaInicio) {

        List<IntegracionGrupoAcademico> integraciones =
                integracionRepository.findByInscripcionIdAndGrupoAcademicoId(
                        inscripcionId,
                        grupoId);

        boolean perteneceAlGrupo = integraciones.stream()
                .anyMatch(integracion ->

                        !fechaInicio.isBefore(
                                integracion.getFechaIngreso())

                        && (integracion.getFechaEgreso() == null
                                || !fechaInicio.isAfter(
                                        integracion.getFechaEgreso()))
                );

        if (!perteneceAlGrupo) {
            throw new IllegalArgumentException(
                    "El alumno no pertenecía al grupo académico seleccionado en la fecha de inicio de la cursada.");
        }
    }
}
