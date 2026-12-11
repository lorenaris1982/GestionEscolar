
package ar.codigomariano.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.AsignacionDocente;
import ar.codigomariano.ejemplo1.domain.ConfiguracionEvaluacion;
import ar.codigomariano.ejemplo1.domain.EscalaCalificacion;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionDocente;
import ar.codigomariano.ejemplo1.domain.EstadoEvaluacion;
import ar.codigomariano.ejemplo1.domain.Evaluacion;
import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.TipoEvaluacion;
import ar.codigomariano.ejemplo1.domain.TipoEscalaCalificacion;
import ar.codigomariano.repository.AsignacionDocenteRepository;
import ar.codigomariano.repository.EscalaCalificacionRepository;
import ar.codigomariano.repository.EvaluacionRepository;

@Service
@Transactional
public class EvaluacionService {

    private final EvaluacionRepository evaluacionRepository;
    private final AsignacionDocenteRepository asignacionRepository;
    private final EscalaCalificacionRepository escalaRepository;

    public EvaluacionService(
            EvaluacionRepository evaluacionRepository,
            AsignacionDocenteRepository asignacionRepository,
            EscalaCalificacionRepository escalaRepository) {

        this.evaluacionRepository = evaluacionRepository;
        this.asignacionRepository = asignacionRepository;
        this.escalaRepository = escalaRepository;
    }

    // =====================================================
    // CREAR EVALUACIÓN
    // =====================================================

    public Evaluacion crearEvaluacion(
            Long asignacionDocenteId,
            Long escalaCalificacionId,
            String nombre,
            String descripcion,
            TipoEvaluacion tipoEvaluacion,
            LocalDate fechaEvaluacion,
            BigDecimal puntajeMaximo,
            BigDecimal ponderacion,
            Long institucionId) {

        validarInstitucionId(institucionId);

        AsignacionDocente asignacion =
                obtenerAsignacionInstitucional(
                        asignacionDocenteId,
                        institucionId);

        EscalaCalificacion escala =
                obtenerEscalaInstitucional(
                        escalaCalificacionId,
                        institucionId);

        validarAsignacionVigente(asignacion, fechaEvaluacion);

        validarCompatibilidadEscala(
                asignacion,
                escala,
                fechaEvaluacion);

        validarPuntajeMaximo(puntajeMaximo, escala);

        Evaluacion evaluacion = new Evaluacion(
                asignacion,
                escala,
                nombre,
                tipoEvaluacion,
                fechaEvaluacion);

        evaluacion.setDescripcion(descripcion);
        evaluacion.setPuntajeMaximo(puntajeMaximo);
        evaluacion.setPonderacion(ponderacion);
        evaluacion.setEstado(EstadoEvaluacion.PLANIFICADA);

        return evaluacionRepository.save(evaluacion);
    }

    // =====================================================
    // LISTAR EVALUACIONES POR INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<Evaluacion> listarPorInstitucion(
            Long institucionId) {

        validarInstitucionId(institucionId);

        return evaluacionRepository
                .findByAsignacionDocenteProfesorPerfilUsuarioInstitucionId(
                        institucionId);
    }

    // =====================================================
    // LISTAR EVALUACIONES POR ASIGNACIÓN DOCENTE
    // =====================================================

    @Transactional(readOnly = true)
    public List<Evaluacion> listarPorAsignacion(
            Long asignacionDocenteId,
            Long institucionId) {

        obtenerAsignacionInstitucional(
                asignacionDocenteId,
                institucionId);

        return evaluacionRepository
                .findByAsignacionDocenteId(asignacionDocenteId);
    }

    // =====================================================
    // EDITAR EVALUACIÓN
    // =====================================================

    public Evaluacion editarEvaluacion(
            Long evaluacionId,
            Long escalaCalificacionId,
            String nombre,
            String descripcion,
            TipoEvaluacion tipoEvaluacion,
            LocalDate fechaEvaluacion,
            BigDecimal puntajeMaximo,
            BigDecimal ponderacion,
            Long institucionId) {

        Evaluacion evaluacion =
                obtenerEvaluacionInstitucional(
                        evaluacionId,
                        institucionId);

        if (evaluacion.getEstado()
                != EstadoEvaluacion.PLANIFICADA) {

            throw new IllegalArgumentException(
                    "Solo se pueden editar evaluaciones planificadas.");
        }

        AsignacionDocente asignacion =
                evaluacion.getAsignacionDocente();

        EscalaCalificacion escala =
                obtenerEscalaInstitucional(
                        escalaCalificacionId,
                        institucionId);

        validarAsignacionVigente(asignacion, fechaEvaluacion);

        validarCompatibilidadEscala(
                asignacion,
                escala,
                fechaEvaluacion);

        validarPuntajeMaximo(puntajeMaximo, escala);

        evaluacion.setEscalaCalificacion(escala);
        evaluacion.setNombre(nombre);
        evaluacion.setDescripcion(descripcion);
        evaluacion.setTipoEvaluacion(tipoEvaluacion);
        evaluacion.setFechaEvaluacion(fechaEvaluacion);
        evaluacion.setPuntajeMaximo(puntajeMaximo);
        evaluacion.setPonderacion(ponderacion);

        return evaluacionRepository.save(evaluacion);
    }

    // =====================================================
    // CAMBIAR ESTADO DE EVALUACIÓN
    // =====================================================

    /**
     * Transiciones permitidas:
     *
     * PLANIFICADA -> REALIZADA
     * PLANIFICADA -> CANCELADA
     * REALIZADA -> CORREGIDA
     *
     * CORREGIDA y CANCELADA son estados finales.
     */

    public Evaluacion cambiarEstado(
            Long evaluacionId,
            EstadoEvaluacion nuevoEstado,
            Long institucionId) {

        if (nuevoEstado == null) {
            throw new IllegalArgumentException(
                    "El nuevo estado de la evaluación es obligatorio.");
        }

        Evaluacion evaluacion =
                obtenerEvaluacionInstitucional(
                        evaluacionId,
                        institucionId);

        EstadoEvaluacion actual = evaluacion.getEstado();

        boolean transicionPermitida =
                (actual == EstadoEvaluacion.PLANIFICADA
                        && (nuevoEstado == EstadoEvaluacion.REALIZADA
                        || nuevoEstado == EstadoEvaluacion.CANCELADA))
                || (actual == EstadoEvaluacion.REALIZADA
                        && nuevoEstado == EstadoEvaluacion.CORREGIDA);

        if (!transicionPermitida) {
            throw new IllegalArgumentException(
                    "No está permitida la transición de "
                    + actual + " a " + nuevoEstado + ".");
        }

        evaluacion.setEstado(nuevoEstado);

        return evaluacionRepository.save(evaluacion);
    }

    // =====================================================
    // OBTENER EVALUACIÓN POR INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public Evaluacion obtenerEvaluacionInstitucional(
            Long evaluacionId,
            Long institucionId) {

        validarInstitucionId(institucionId);

        if (evaluacionId == null) {
            throw new IllegalArgumentException(
                    "El identificador de la evaluación es obligatorio.");
        }

        return evaluacionRepository
                .findByIdAndAsignacionDocenteProfesorPerfilUsuarioInstitucionId(
                        evaluacionId,
                        institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la evaluación en esta institución."));
    }

    // =====================================================
    // OBTENER ASIGNACIÓN DOCENTE
    // =====================================================

    private AsignacionDocente obtenerAsignacionInstitucional(
            Long asignacionId,
            Long institucionId) {

        validarInstitucionId(institucionId);

        if (asignacionId == null) {
            throw new IllegalArgumentException(
                    "La asignación docente es obligatoria.");
        }

        AsignacionDocente asignacion =
                asignacionRepository.findById(asignacionId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No se encontró la asignación docente."));

        if (asignacion.getProfesor() == null
                || asignacion.getProfesor().getPerfilUsuario() == null
                || asignacion.getProfesor().getPerfilUsuario()
                        .getInstitucion() == null
                || !institucionId.equals(
                        asignacion.getProfesor().getPerfilUsuario()
                                .getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La asignación docente no pertenece a esta institución.");
        }

        return asignacion;
    }

    // =====================================================
    // OBTENER ESCALA DE CALIFICACIÓN
    // =====================================================

    private EscalaCalificacion obtenerEscalaInstitucional(
            Long escalaId,
            Long institucionId) {

        if (escalaId == null) {
            throw new IllegalArgumentException(
                    "La escala de calificación es obligatoria.");
        }

        EscalaCalificacion escala =
                escalaRepository.findById(escalaId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "No se encontró la escala de calificación."));

        if (!escala.isActiva()
                || escala.getConfiguracionEvaluacion() == null
                || !escala.getConfiguracionEvaluacion().isActiva()
                || escala.getConfiguracionEvaluacion()
                        .getInstitucion() == null
                || !institucionId.equals(
                        escala.getConfiguracionEvaluacion()
                                .getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La escala no está activa o no pertenece a esta institución.");
        }

        return escala;
    }

    // =====================================================
    // VALIDAR VIGENCIA DE ASIGNACIÓN DOCENTE
    // =====================================================

    private void validarAsignacionVigente(
            AsignacionDocente asignacion,
            LocalDate fechaEvaluacion) {

        if (fechaEvaluacion == null) {
            throw new IllegalArgumentException(
                    "La fecha de evaluación es obligatoria.");
        }

        if (asignacion.getEstado()
                != EstadoAsignacionDocente.ACTIVA) {

            throw new IllegalArgumentException(
                    "La evaluación requiere una asignación docente activa.");
        }

        if (asignacion.getFechaInicio() == null
                || fechaEvaluacion.isBefore(asignacion.getFechaInicio())
                || (asignacion.getFechaFin() != null
                && fechaEvaluacion.isAfter(asignacion.getFechaFin()))) {

            throw new IllegalArgumentException(
                    "La fecha de evaluación está fuera de la vigencia de la asignación docente.");
        }

        if (asignacion.getPeriodoLectivo() == null
                || fechaEvaluacion.isBefore(
                        asignacion.getPeriodoLectivo().getFechaInicio())
                || fechaEvaluacion.isAfter(
                        asignacion.getPeriodoLectivo().getFechaFin())) {

            throw new IllegalArgumentException(
                    "La fecha de evaluación está fuera del período lectivo.");
        }
    }

    // =====================================================
    // VALIDAR COMPATIBILIDAD DE ESCALA
    // =====================================================

    private void validarCompatibilidadEscala(
            AsignacionDocente asignacion,
            EscalaCalificacion escala,
            LocalDate fechaEvaluacion) {

        if (asignacion.getMateriaPlanEstudio() == null
                || asignacion.getMateriaPlanEstudio()
                        .getPlanEstudio() == null
                || asignacion.getMateriaPlanEstudio()
                        .getPlanEstudio().getOfertaEducativa() == null
                || asignacion.getGrupoAcademico() == null
                || asignacion.getGrupoAcademico()
                        .getOfertaEducativa() == null
                || asignacion.getPeriodoLectivo() == null
                || asignacion.getPeriodoLectivo()
                        .getOfertaEducativa() == null) {

            throw new IllegalArgumentException(
                    "La asignación docente tiene relaciones académicas incompletas.");
        }

        OfertaEducativa oferta = asignacion.getPeriodoLectivo()
                .getOfertaEducativa();

        Long ofertaId = oferta.getId();

        if (!ofertaId.equals(
                asignacion.getGrupoAcademico()
                        .getOfertaEducativa().getId())
                || !ofertaId.equals(
                        asignacion.getMateriaPlanEstudio()
                                .getPlanEstudio()
                                .getOfertaEducativa().getId())) {

            throw new IllegalArgumentException(
                    "El grupo, la materia y el período deben pertenecer a la misma oferta educativa.");
        }

        ConfiguracionEvaluacion configuracion =
                escala.getConfiguracionEvaluacion();

        if (!oferta.getInstitucion().getId().equals(
                configuracion.getInstitucion().getId())
                || oferta.getNivelEducativo()
                        != configuracion.getNivelEducativo()) {

            throw new IllegalArgumentException(
                    "La escala no corresponde a la institución y al nivel educativo de la asignación.");
        }

        LocalDate desde = configuracion.getFechaVigenciaDesde();
        LocalDate hasta = configuracion.getFechaVigenciaHasta();

        if (desde == null
                || fechaEvaluacion.isBefore(desde)
                || (hasta != null && fechaEvaluacion.isAfter(hasta))) {

            throw new IllegalArgumentException(
                    "La configuración de la escala no está vigente en la fecha de evaluación.");
        }
    }

    // =====================================================
    // VALIDAR PUNTAJE MÁXIMO
    // =====================================================

    private void validarPuntajeMaximo(
            BigDecimal puntajeMaximo,
            EscalaCalificacion escala) {

        if (puntajeMaximo != null
                && puntajeMaximo.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "El puntaje máximo debe ser mayor que cero.");
        }

        if (puntajeMaximo != null
                && escala.getConfiguracionEvaluacion()
                        .getTipoEscala()
                        != TipoEscalaCalificacion.NUMERICA) {

            throw new IllegalArgumentException(
                    "El puntaje máximo solo corresponde a escalas numéricas.");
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

