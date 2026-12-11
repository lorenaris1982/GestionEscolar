
package ar.codigomariano.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.EstadoInscripcion;
import ar.codigomariano.ejemplo1.domain.EstadoIntegracionGrupo;
import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.Inscripcion;
import ar.codigomariano.ejemplo1.domain.IntegracionGrupoAcademico;
import ar.codigomariano.repository.IntegracionGrupoAcademicoRepository;

@Service
public class IntegracionGrupoAcademicoService {

    private final IntegracionGrupoAcademicoRepository integracionRepository;
    private final InscripcionService inscripcionService;
    private final GrupoAcademicoService grupoService;

    public IntegracionGrupoAcademicoService(
            IntegracionGrupoAcademicoRepository integracionRepository,
            InscripcionService inscripcionService,
            GrupoAcademicoService grupoService) {

        this.integracionRepository = integracionRepository;
        this.inscripcionService = inscripcionService;
        this.grupoService = grupoService;
    }

    // =====================================================
    // LISTAR HISTORIAL DE UNA INSCRIPCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<IntegracionGrupoAcademico> listarPorInscripcion(
            Long inscripcionId,
            Long institucionId) {

        Inscripcion inscripcion = inscripcionService.obtenerInscripcion(
                inscripcionId, institucionId);

        return integracionRepository
                .findByInscripcionIdOrderByFechaIngresoAscIdAsc(
                        inscripcion.getId());
    }

    // =====================================================
    // LISTAR INTEGRACIONES DE UN ALUMNO
    // =====================================================

    @Transactional(readOnly = true)
    public List<IntegracionGrupoAcademico> listarPorAlumno(
            Long alumnoId,
            Long institucionId) {

        inscripcionService.listarPorAlumno(
                alumnoId, institucionId);

        return integracionRepository
                .findByInscripcionAlumnoPerfilUsuarioInstitucionId(
                        institucionId)
                .stream()
                .filter(integracion ->
                        integracion.getInscripcion()
                                .getAlumno().getId().equals(alumnoId))
                .sorted((a, b) ->
                        a.getFechaIngreso().compareTo(b.getFechaIngreso()))
                .toList();
    }

    // =====================================================
    // ASIGNAR ALUMNO A UN GRUPO ACADÉMICO
    // =====================================================


@Transactional
public IntegracionGrupoAcademico integrarAlumno(
        Long inscripcionId,
        Long grupoAcademicoId,
        LocalDate fechaIngreso,
        Long institucionId) {

    Inscripcion inscripcion = inscripcionService.obtenerInscripcion(
            inscripcionId, institucionId);

    validarInscripcionActiva(inscripcion);

    GrupoAcademico grupo = grupoService.obtenerGrupo(
            grupoAcademicoId, institucionId);

    if (!grupo.isActivo()) {
        throw new IllegalArgumentException(
                "El grupo académico se encuentra inactivo.");
    }

    validarMismaOferta(inscripcion, grupo);

    LocalDate fecha = fechaIngreso != null
            ? fechaIngreso
            : LocalDate.now();

    if (inscripcion.getFechaIngreso() != null
            && fecha.isBefore(inscripcion.getFechaIngreso())) {

        throw new IllegalArgumentException(
                "La fecha de integración no puede ser anterior al ingreso del alumno.");
    }

    // Recuperar TODAS las integraciones históricas de la inscripción.
    List<IntegracionGrupoAcademico> historial =
            integracionRepository
                    .findByInscripcionIdOrderByFechaIngresoAscIdAsc(
                            inscripcionId);

    for (IntegracionGrupoAcademico anterior : historial) {

        // No permitir registrar un movimiento anterior a uno ya existente.
        if (fecha.isBefore(anterior.getFechaIngreso())) {
            throw new IllegalArgumentException(
                    "La fecha de ingreso al nuevo grupo no puede ser anterior a una integración registrada en el historial.");
        }

        // No permitir ingresar a un nuevo grupo antes del egreso anterior.
        if (anterior.getFechaEgreso() != null
                && fecha.isBefore(anterior.getFechaEgreso())) {

            throw new IllegalArgumentException(
                    "La fecha de ingreso al nuevo grupo no puede ser anterior a la fecha de egreso del grupo anterior.");
        }

        // No permitir duplicar una integración que sigue activa.
        if (anterior.getEstado() == EstadoIntegracionGrupo.ACTIVA) {

            if (anterior.getGrupoAcademico().getId()
                    .equals(grupo.getId())) {

                throw new IllegalArgumentException(
                        "El alumno ya se encuentra integrado a este grupo.");
            }

            // Cerrar la integración anterior en la fecha del traslado.
            anterior.setFechaEgreso(fecha);
            anterior.setEstado(
                    EstadoIntegracionGrupo.FINALIZADA);

            integracionRepository.save(anterior);
        }
    }

    // Crear el nuevo registro sin modificar el historial anterior.
    IntegracionGrupoAcademico nuevaIntegracion =
            new IntegracionGrupoAcademico(
                    inscripcion,
                    grupo,
                    fecha);

    nuevaIntegracion.setEstado(
            EstadoIntegracionGrupo.ACTIVA);

    return integracionRepository.save(nuevaIntegracion);
}


    // =====================================================
    // FINALIZAR INTEGRACIÓN
    // =====================================================

    @Transactional
    public void finalizarIntegracion(
            Long integracionId,
            LocalDate fechaEgreso,
            Long institucionId) {

        IntegracionGrupoAcademico integracion =
                obtenerIntegracionDeInstitucion(
                        integracionId, institucionId);

        if (integracion.getEstado()
                != EstadoIntegracionGrupo.ACTIVA) {

            throw new IllegalArgumentException(
                    "Solamente se pueden finalizar integraciones activas.");
        }

        LocalDate fecha = fechaEgreso != null
                ? fechaEgreso
                : LocalDate.now();

        if (fecha.isBefore(integracion.getFechaIngreso())) {
            throw new IllegalArgumentException(
                    "La fecha de egreso no puede ser anterior al ingreso.");
        }

        integracion.setFechaEgreso(fecha);
        integracion.setEstado(EstadoIntegracionGrupo.FINALIZADA);

        integracionRepository.save(integracion);
    }

    // =====================================================
    // ANULAR INTEGRACIÓN
    // =====================================================

    @Transactional
    public void anularIntegracion(
            Long integracionId,
            LocalDate fechaEgreso,
            Long institucionId) {

        IntegracionGrupoAcademico integracion =
                obtenerIntegracionDeInstitucion(
                        integracionId, institucionId);

        if (integracion.getEstado()
                != EstadoIntegracionGrupo.ACTIVA) {

            throw new IllegalArgumentException(
                    "Solamente se pueden anular integraciones activas.");
        }

        LocalDate fecha = fechaEgreso != null
                ? fechaEgreso
                : LocalDate.now();

        if (fecha.isBefore(integracion.getFechaIngreso())) {
            throw new IllegalArgumentException(
                    "La fecha de anulación no puede ser anterior al ingreso.");
        }

        integracion.setFechaEgreso(fecha);
        integracion.setEstado(EstadoIntegracionGrupo.ANULADA);

        integracionRepository.save(integracion);
    }

    // =====================================================
    // OBTENER INTEGRACIÓN DENTRO DE LA INSTITUCIÓN
    // =====================================================

    private IntegracionGrupoAcademico obtenerIntegracionDeInstitucion(
            Long integracionId,
            Long institucionId) {

        if (integracionId == null) {
            throw new IllegalArgumentException(
                    "La integración es obligatoria.");
        }

        IntegracionGrupoAcademico integracion =
                integracionRepository.findById(integracionId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "La integración no existe."));

        inscripcionService.obtenerInscripcion(
                integracion.getInscripcion().getId(),
                institucionId);

        return integracion;
    }

    // =====================================================
    // VALIDAR INSCRIPCIÓN ACTIVA
    // =====================================================

    private void validarInscripcionActiva(Inscripcion inscripcion) {

        if (inscripcion.getEstado() != EstadoInscripcion.ACTIVA) {
            throw new IllegalArgumentException(
                    "Solamente se pueden integrar alumnos con inscripción activa.");
        }
    }

    // =====================================================
    // VALIDAR MISMA OFERTA EDUCATIVA
    // =====================================================

    private void validarMismaOferta(
            Inscripcion inscripcion,
            GrupoAcademico grupo) {

        if (inscripcion.getOfertaEducativa() == null
                || grupo.getOfertaEducativa() == null
                || inscripcion.getOfertaEducativa().getId() == null
                || grupo.getOfertaEducativa().getId() == null
                || !inscripcion.getOfertaEducativa().getId()
                        .equals(grupo.getOfertaEducativa().getId())) {

            throw new IllegalArgumentException(
                    "El grupo académico no corresponde a la oferta educativa de la inscripción.");
        }
    }
}
