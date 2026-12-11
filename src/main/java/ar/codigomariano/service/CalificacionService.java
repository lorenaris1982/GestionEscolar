
package ar.codigomariano.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.*;
import ar.codigomariano.repository.*;

@Service
@Transactional
public class CalificacionService {

    private final CalificacionRepository calificacionRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final CursadaRepository cursadaRepository;
    private final IntegracionGrupoAcademicoRepository integracionRepository;
    private final PerfilUsuarioRepository perfilUsuarioRepository;
    private final ProfesorRepository profesorRepository;
    private final AsignacionDocenteRepository asignacionDocenteRepository;
    private final AsignacionPreceptorRepository asignacionPreceptorRepository;
    private final ValorEscalaRepository valorEscalaRepository;

    public CalificacionService(
            CalificacionRepository calificacionRepository,
            EvaluacionRepository evaluacionRepository,
            CursadaRepository cursadaRepository,
            IntegracionGrupoAcademicoRepository integracionRepository,
            PerfilUsuarioRepository perfilUsuarioRepository,
            ProfesorRepository profesorRepository,
            AsignacionDocenteRepository asignacionDocenteRepository,
            AsignacionPreceptorRepository asignacionPreceptorRepository,
            ValorEscalaRepository valorEscalaRepository) {

        this.calificacionRepository = calificacionRepository;
        this.evaluacionRepository = evaluacionRepository;
        this.cursadaRepository = cursadaRepository;
        this.integracionRepository = integracionRepository;
        this.perfilUsuarioRepository = perfilUsuarioRepository;
        this.profesorRepository = profesorRepository;
        this.asignacionDocenteRepository = asignacionDocenteRepository;
        this.asignacionPreceptorRepository = asignacionPreceptorRepository;
        this.valorEscalaRepository = valorEscalaRepository;
    }

    /**
     * Registra una calificación.
     *
     * El perfilUsuarioId debe provenir del contexto
     * de autenticación, nunca del formulario.
     */
    public Calificacion registrarCalificacion(
            Long evaluacionId,
            Long cursadaId,
            BigDecimal notaNumerica,
            Long valorEscalaId,
            String observacion,
            String dniAutenticado,
            Long perfilUsuarioId) {

        if (evaluacionId == null
                || cursadaId == null
                || perfilUsuarioId == null) {
            throw new IllegalArgumentException(
                    "Faltan datos obligatorios para registrar la calificación.");
        }

        PerfilUsuario perfil = obtenerPerfilActivo(perfilUsuarioId);
        
        if (dniAutenticado == null
                || dniAutenticado.isBlank()
                || !perfil.getIdentidadUsuario().getDni()
                        .equals(dniAutenticado)) {

            throw new IllegalArgumentException(
                    "El perfil seleccionado no pertenece al usuario autenticado."
            );
        }

        Evaluacion evaluacion = evaluacionRepository.findById(evaluacionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la evaluación."));

        Cursada cursada = cursadaRepository.findById(cursadaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la cursada."));

        validarEvaluacion(evaluacion);
        validarContextoAcademico(evaluacion, cursada);
        validarPermisoDeCarga(perfil, evaluacion);
        validarIntegracionHistorica(cursada, evaluacion);

        if (calificacionRepository.existsByEvaluacionIdAndCursadaId(
                evaluacionId, cursadaId)) {
            throw new IllegalArgumentException(
                    "Ya existe una calificación para esta evaluación y cursada.");
        }

        ValorEscala valorEscala = resolverValorEscala(
                evaluacion, notaNumerica, valorEscalaId);

        Calificacion calificacion = new Calificacion(
                evaluacion,
                cursada,
                LocalDateTime.now());

        calificacion.setNotaNumerica(notaNumerica);
        calificacion.setValorEscala(valorEscala);
        calificacion.setObservacion(observacion);

        return calificacionRepository.save(calificacion);
    }

    private PerfilUsuario obtenerPerfilActivo(Long perfilUsuarioId) {

        PerfilUsuario perfil = perfilUsuarioRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil seleccionado."));

        if (!perfil.isActivo()) {
            throw new IllegalArgumentException(
                    "El perfil seleccionado está inactivo.");
        }

        if (perfil.getIdentidadUsuario() == null) {
            throw new IllegalArgumentException(
                    "El perfil no tiene una identidad asociada.");
        }

        if (perfil.getInstitucion() == null
                || !perfil.getInstitucion().isActiva()) {
            throw new IllegalArgumentException(
                    "La institución del perfil no está activa.");
        }

        if (perfil.getInstitucion().getOrganizacion() == null
                || !perfil.getInstitucion().getOrganizacion().isActiva()) {
            throw new IllegalArgumentException(
                    "La organización de la institución no está activa.");
        }

        if (perfil.getSede() != null) {

            if (!perfil.getSede().isActiva()) {
                throw new IllegalArgumentException(
                        "La sede del perfil está inactiva.");
            }

            if (!perfil.getSede().getInstitucion().getId()
                    .equals(perfil.getInstitucion().getId())) {
                throw new IllegalArgumentException(
                        "La sede no pertenece a la institución del perfil.");
            }
        }

        return perfil;
    }

    private void validarEvaluacion(Evaluacion evaluacion) {

        if (evaluacion.getEstado() != EstadoEvaluacion.REALIZADA
                && evaluacion.getEstado() != EstadoEvaluacion.CORREGIDA) {
            throw new IllegalArgumentException(
                    "Solo se pueden cargar calificaciones en evaluaciones realizadas o corregidas.");
        }

        if (evaluacion.getFechaEvaluacion() == null) {
            throw new IllegalArgumentException(
                    "La evaluación no tiene una fecha definida.");
        }

        if (evaluacion.getAsignacionDocente() == null) {
            throw new IllegalArgumentException(
                    "La evaluación no tiene una asignación docente.");
        }
    }


private void validarContextoAcademico(
        Evaluacion evaluacion,
        Cursada cursada) {

    AsignacionDocente asignacion = evaluacion.getAsignacionDocente();

    if (cursada.getInscripcion() == null
            || cursada.getMateriaPlanEstudio() == null
            || cursada.getGrupoAcademico() == null
            || cursada.getPeriodoLectivo() == null) {

        throw new IllegalArgumentException(
                "La cursada tiene datos académicos incompletos.");
    }

    if (asignacion.getGrupoAcademico() == null
            || asignacion.getPeriodoLectivo() == null
            || asignacion.getMateriaPlanEstudio() == null
            || asignacion.getProfesor() == null
            || asignacion.getProfesor().getPerfilUsuario() == null
            || asignacion.getProfesor().getPerfilUsuario().getInstitucion() == null) {

        throw new IllegalArgumentException(
                "La asignación docente tiene datos académicos incompletos.");
    }

    // El período lectivo debe coincidir.
    if (!asignacion.getPeriodoLectivo().getId()
            .equals(cursada.getPeriodoLectivo().getId())) {

        throw new IllegalArgumentException(
                "La cursada no pertenece al período de la evaluación.");
    }

    // La materia debe coincidir.
    if (!asignacion.getMateriaPlanEstudio().getId()
            .equals(cursada.getMateriaPlanEstudio().getId())) {

        throw new IllegalArgumentException(
                "La materia de la cursada no coincide con la evaluación.");
    }

    // La institución debe coincidir.
    if (!cursada.getInscripcion().getOfertaEducativa()
            .getInstitucion().getId().equals(
                    asignacion.getProfesor().getPerfilUsuario()
                            .getInstitucion().getId())) {

        throw new IllegalArgumentException(
                "La cursada y la asignación docente pertenecen a instituciones diferentes.");
    }

    LocalDate fecha = evaluacion.getFechaEvaluacion();

    // La evaluación debe estar dentro del período lectivo.
    if (fecha.isBefore(asignacion.getPeriodoLectivo().getFechaInicio())
            || fecha.isAfter(asignacion.getPeriodoLectivo().getFechaFin())) {

        throw new IllegalArgumentException(
                "La fecha de evaluación está fuera del período lectivo.");
    }

    // La evaluación debe estar dentro de la vigencia de la cursada.
    if (fecha.isBefore(cursada.getFechaInicio())
            || (cursada.getFechaFin() != null
            && fecha.isAfter(cursada.getFechaFin()))) {

        throw new IllegalArgumentException(
                "La fecha de evaluación está fuera de la vigencia de la cursada.");
    }

    // La escala debe estar activa.
    if (evaluacion.getEscalaCalificacion() == null
            || !evaluacion.getEscalaCalificacion().isActiva()) {

        throw new IllegalArgumentException(
                "La escala de calificación no está activa.");
    }

    ConfiguracionEvaluacion configuracion =
            evaluacion.getEscalaCalificacion()
                    .getConfiguracionEvaluacion();

    if (configuracion == null || !configuracion.isActiva()) {

        throw new IllegalArgumentException(
                "La configuración de evaluación no está activa.");
    }

    // La configuración debe estar vigente en la fecha de evaluación.
    LocalDate fechaDesde = configuracion.getFechaVigenciaDesde();
    LocalDate fechaHasta = configuracion.getFechaVigenciaHasta();

    if (fechaDesde == null
            || fecha.isBefore(fechaDesde)
            || (fechaHasta != null && fecha.isAfter(fechaHasta))) {

        throw new IllegalArgumentException(
                "La configuración de evaluación no está vigente para esta fecha.");
    }

    OfertaEducativa oferta =
            cursada.getInscripcion().getOfertaEducativa();

    if (!configuracion.getInstitucion().getId()
            .equals(oferta.getInstitucion().getId())) {

        throw new IllegalArgumentException(
                "La escala no pertenece a la institución del alumno.");
    }

    if (configuracion.getNivelEducativo()
            != oferta.getNivelEducativo()) {

        throw new IllegalArgumentException(
                "La escala no corresponde al nivel educativo del alumno.");
    }
}


    private void validarPermisoDeCarga(
            PerfilUsuario perfil,
            Evaluacion evaluacion) {

        LocalDate fecha = evaluacion.getFechaEvaluacion();
        AsignacionDocente asignacion = evaluacion.getAsignacionDocente();

        if (perfil.getRol() == RolUsuario.PROFESOR) {

            Profesor profesor = profesorRepository
                    .findByPerfilUsuarioId(perfil.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El perfil no tiene un registro de profesor asociado."));

            List<AsignacionDocente> asignaciones =
                    asignacionDocenteRepository
                            .findByGrupoAcademicoIdAndPeriodoLectivoId(
                                    asignacion.getGrupoAcademico().getId(),
                                    asignacion.getPeriodoLectivo().getId());

            boolean autorizada = asignaciones.stream().anyMatch(a ->
                    a.getId().equals(asignacion.getId())
                    && a.getProfesor().getId().equals(profesor.getId())
                    && a.getMateriaPlanEstudio().getId()
                            .equals(asignacion.getMateriaPlanEstudio().getId())
                    && a.getEstado() == EstadoAsignacionDocente.ACTIVA
                    && fechaDentroDeAsignacion(
                            fecha, a.getFechaInicio(), a.getFechaFin()));

            if (!autorizada) {
                throw new IllegalArgumentException(
                        "No tenés una asignación docente activa para esta evaluación.");
            }

            validarSedeDelPerfil(perfil, asignacion.getGrupoAcademico());

            return;
        }

        if (perfil.getRol() == RolUsuario.PRECEPTOR) {

            List<AsignacionPreceptor> asignaciones =
                    asignacionPreceptorRepository
                            .findByPerfilUsuarioIdAndPeriodoLectivoId(
                                    perfil.getId(),
                                    asignacion.getPeriodoLectivo().getId());

            boolean autorizada = asignaciones.stream().anyMatch(a ->
                    a.getGrupoAcademico().getId().equals(
                            asignacion.getGrupoAcademico().getId())
                    && a.getEstado() == EstadoAsignacionPreceptor.ACTIVA
                    && fechaDentroDeAsignacion(
                            fecha, a.getFechaInicio(), a.getFechaFin()));

            if (!autorizada) {
                throw new IllegalArgumentException(
                        "No tenés una asignación activa para este grupo y período.");
            }

            validarSedeDelPerfil(perfil, asignacion.getGrupoAcademico());

            return;
        }

        throw new IllegalArgumentException(
                "El perfil seleccionado no tiene permisos para cargar calificaciones.");
    }

    private void validarSedeDelPerfil(
            PerfilUsuario perfil,
            GrupoAcademico grupo) {

        if (perfil.getSede() != null) {

            if (grupo.getSede() == null
                    || !perfil.getSede().getId()
                            .equals(grupo.getSede().getId())) {
                throw new IllegalArgumentException(
                        "El grupo está fuera del ámbito de la sede del perfil.");
            }
        }
    }

    private boolean fechaDentroDeAsignacion(
            LocalDate fecha,
            LocalDate desde,
            LocalDate hasta) {

        return desde != null
                && !fecha.isBefore(desde)
                && (hasta == null || !fecha.isAfter(hasta));
    }

    private void validarIntegracionHistorica(
            Cursada cursada,
            Evaluacion evaluacion) {

        LocalDate fechaEvaluacion = evaluacion.getFechaEvaluacion();

        List<IntegracionGrupoAcademico> integraciones =
                integracionRepository.findByInscripcionIdAndGrupoAcademicoId(
                        cursada.getInscripcion().getId(),
                        evaluacion.getAsignacionDocente()
                                .getGrupoAcademico().getId());

        boolean perteneciaAlGrupo = integraciones.stream().anyMatch(i -> {

            if (i.getEstado() == EstadoIntegracionGrupo.ANULADA) {
                return false;
            }

            LocalDate ingreso = i.getFechaIngreso();
            LocalDate egreso = i.getFechaEgreso();

            return ingreso != null
                    && !fechaEvaluacion.isBefore(ingreso)
                    && (egreso == null || !fechaEvaluacion.isAfter(egreso));
        });

        if (!perteneciaAlGrupo) {
            throw new IllegalArgumentException(
                    "El alumno no pertenecía a este grupo en la fecha de evaluación.");
        }
    }

    private ValorEscala resolverValorEscala(
            Evaluacion evaluacion,
            BigDecimal notaNumerica,
            Long valorEscalaId) {

        EscalaCalificacion escala = evaluacion.getEscalaCalificacion();

        ConfiguracionEvaluacion configuracion =
                escala.getConfiguracionEvaluacion();

        if (configuracion.getTipoEscala()
                == TipoEscalaCalificacion.NUMERICA) {

            if (notaNumerica == null || valorEscalaId != null) {
                throw new IllegalArgumentException(
                        "Para una escala numérica se debe informar únicamente la nota numérica.");
            }

            validarNotaNumerica(notaNumerica, configuracion,
                    evaluacion.getPuntajeMaximo());

            List<ValorEscala> valores =
                    valorEscalaRepository
                            .findByEscalaCalificacionIdAndActivoTrue(
                                    escala.getId());

            return valores.stream()
                    .filter(v -> correspondeAlValor(v, notaNumerica))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "La nota no corresponde a ningún rango o valor de la escala."));
        }

        if (notaNumerica != null || valorEscalaId == null) {
            throw new IllegalArgumentException(
                    "Para esta escala se debe seleccionar un valor y no ingresar una nota numérica.");
        }

        ValorEscala valor = valorEscalaRepository
                .findByIdAndEscalaCalificacionId(
                        valorEscalaId, escala.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "El valor seleccionado no pertenece a la escala de la evaluación."));

        if (!valor.isActivo()) {
            throw new IllegalArgumentException(
                    "El valor de escala seleccionado está inactivo.");
        }

        return valor;
    }

    private void validarNotaNumerica(
            BigDecimal nota,
            ConfiguracionEvaluacion configuracion,
            BigDecimal puntajeMaximo) {

        if (nota.compareTo(configuracion.getNotaMinima()) < 0
                || nota.compareTo(configuracion.getNotaMaxima()) > 0) {
            throw new IllegalArgumentException(
                    "La nota está fuera de los límites permitidos.");
        }

        if (!configuracion.isPermiteDecimales()
                && nota.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException(
                    "La configuración no permite notas decimales.");
        }

        if (puntajeMaximo != null
                && nota.compareTo(puntajeMaximo) > 0) {
            throw new IllegalArgumentException(
                    "La nota supera el puntaje máximo de la evaluación.");
        }
    }

    private boolean correspondeAlValor(
            ValorEscala valor,
            BigDecimal nota) {

        if (valor.getValorNumerico() != null) {
            return valor.getValorNumerico().compareTo(nota) == 0;
        }

        return valor.getValorMinimo() != null
                && valor.getValorMaximo() != null
                && nota.compareTo(valor.getValorMinimo()) >= 0
                && nota.compareTo(valor.getValorMaximo()) <= 0;
    }
}
