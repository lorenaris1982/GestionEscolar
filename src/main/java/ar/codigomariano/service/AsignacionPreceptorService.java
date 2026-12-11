
package ar.codigomariano.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.AsignacionPreceptor;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionPreceptor;
import ar.codigomariano.ejemplo1.domain.EstadoPeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.PeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.RolUsuario;

import ar.codigomariano.repository.AsignacionPreceptorRepository;
import ar.codigomariano.repository.GrupoAcademicoRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.PeriodoLectivoRepository;

@Service
@Transactional
public class AsignacionPreceptorService {

    private final AsignacionPreceptorRepository asignacionRepository;
    private final PerfilUsuarioRepository perfilRepository;
    private final GrupoAcademicoRepository grupoRepository;
    private final PeriodoLectivoRepository periodoRepository;

    public AsignacionPreceptorService(
            AsignacionPreceptorRepository asignacionRepository,
            PerfilUsuarioRepository perfilRepository,
            GrupoAcademicoRepository grupoRepository,
            PeriodoLectivoRepository periodoRepository) {

        this.asignacionRepository = asignacionRepository;
        this.perfilRepository = perfilRepository;
        this.grupoRepository = grupoRepository;
        this.periodoRepository = periodoRepository;
    }

    // --------------------------------------------------
    // CREAR ASIGNACIÓN
    // --------------------------------------------------

    public AsignacionPreceptor asignarPreceptor(
            Long perfilUsuarioId,
            Long grupoAcademicoId,
            Long periodoLectivoId,
            LocalDate fechaInicio,
            Long institucionId) {

        if (perfilUsuarioId == null
                || grupoAcademicoId == null
                || periodoLectivoId == null
                || institucionId == null
                || fechaInicio == null) {

            throw new IllegalArgumentException(
                    "Todos los datos de la asignación son obligatorios."
            );
        }

        PerfilUsuario preceptor = obtenerPreceptor(
                perfilUsuarioId,
                institucionId
        );

        GrupoAcademico grupo = grupoRepository.findById(grupoAcademicoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El grupo académico no existe."
                ));

        PeriodoLectivo periodo = periodoRepository.findById(periodoLectivoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El período lectivo no existe."
                ));

        validarGrupo(grupo, institucionId);

        validarPeriodo(periodo, institucionId);

        validarRelacionGrupoPeriodo(grupo, periodo);

        validarFechaInicio(fechaInicio, periodo);

        boolean existe = asignacionRepository
                .existsByPerfilUsuarioIdAndGrupoAcademicoIdAndPeriodoLectivoId(
                        perfilUsuarioId,
                        grupoAcademicoId,
                        periodoLectivoId
                );

        if (existe) {
            throw new IllegalArgumentException(
                    "Ya existe una asignación de este preceptor "
                    + "para el grupo y período seleccionados."
            );
        }

        AsignacionPreceptor asignacion = new AsignacionPreceptor(
                preceptor,
                grupo,
                periodo,
                fechaInicio
        );

        return asignacionRepository.save(asignacion);
    }

    // --------------------------------------------------
    // LISTAR ASIGNACIONES DE UNA INSTITUCIÓN
    // --------------------------------------------------

    @Transactional(readOnly = true)
    public List<AsignacionPreceptor> listarPorInstitucion(
            Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "La institución es obligatoria."
            );
        }

        return asignacionRepository
                .findByPerfilUsuarioInstitucionId(institucionId);
    }

    // --------------------------------------------------
    // LISTAR ASIGNACIONES DE UN PRECEPTOR
    // --------------------------------------------------

    @Transactional(readOnly = true)
    public List<AsignacionPreceptor> listarPorPreceptor(
            Long perfilUsuarioId,
            Long institucionId) {

        PerfilUsuario preceptor = obtenerPreceptor(
                perfilUsuarioId,
                institucionId
        );

        return asignacionRepository.findByPerfilUsuarioId(
                preceptor.getId()
        );
    }

    // --------------------------------------------------
    // CAMBIAR ESTADO DE UNA ASIGNACIÓN
    // --------------------------------------------------

    public AsignacionPreceptor cambiarEstado(
            Long asignacionId,
            EstadoAsignacionPreceptor nuevoEstado,
            LocalDate fechaFin,
            Long institucionId) {

        if (asignacionId == null
                || nuevoEstado == null
                || institucionId == null) {

            throw new IllegalArgumentException(
                    "Los datos para modificar la asignación son obligatorios."
            );
        }

        AsignacionPreceptor asignacion = asignacionRepository
                .findById(asignacionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La asignación de preceptor no existe."
                ));

        if (!asignacion.getPerfilUsuario()
                .getInstitucion().getId().equals(institucionId)) {

            throw new IllegalArgumentException(
                    "La asignación no pertenece a esta institución."
            );
        }

        EstadoAsignacionPreceptor estadoActual = asignacion.getEstado();

        if (estadoActual == EstadoAsignacionPreceptor.FINALIZADA
                || estadoActual == EstadoAsignacionPreceptor.CANCELADA) {

            throw new IllegalArgumentException(
                    "No se puede modificar una asignación finalizada o cancelada."
            );
        }

        if (nuevoEstado == EstadoAsignacionPreceptor.PLANIFICADA) {

            throw new IllegalArgumentException(
                    "No se puede volver una asignación a estado PLANIFICADA."
            );
        }

        if (nuevoEstado == EstadoAsignacionPreceptor.ACTIVA) {

            if (estadoActual != EstadoAsignacionPreceptor.PLANIFICADA) {
                throw new IllegalArgumentException(
                        "Solo se puede activar una asignación planificada."
                );
            }

            asignacion.setEstado(nuevoEstado);
            asignacion.setFechaFin(null);

        } else if (nuevoEstado == EstadoAsignacionPreceptor.FINALIZADA) {

            if (estadoActual != EstadoAsignacionPreceptor.ACTIVA) {
                throw new IllegalArgumentException(
                        "Solo se puede finalizar una asignación activa."
                );
            }

            if (fechaFin == null) {
                throw new IllegalArgumentException(
                        "La fecha de finalización es obligatoria."
                );
            }

            if (fechaFin.isBefore(asignacion.getFechaInicio())) {
                throw new IllegalArgumentException(
                        "La fecha de finalización no puede ser anterior al inicio."
                );
            }

            if (fechaFin.isAfter(
                    asignacion.getPeriodoLectivo().getFechaFin())) {

                throw new IllegalArgumentException(
                        "La fecha de finalización no puede superar "
                        + "la fecha de fin del período lectivo."
                );
            }

            asignacion.setFechaFin(fechaFin);
            asignacion.setEstado(nuevoEstado);

        } else if (nuevoEstado == EstadoAsignacionPreceptor.CANCELADA) {

            asignacion.setEstado(nuevoEstado);

            if (fechaFin != null) {

                if (fechaFin.isBefore(asignacion.getFechaInicio())) {
                    throw new IllegalArgumentException(
                            "La fecha de cancelación no puede ser anterior al inicio."
                    );
                }

                asignacion.setFechaFin(fechaFin);
            }

        }

        return asignacionRepository.save(asignacion);
    }

    // --------------------------------------------------
    // VALIDAR PERFIL DEL PRECEPTOR
    // --------------------------------------------------

    private PerfilUsuario obtenerPreceptor(
            Long perfilUsuarioId,
            Long institucionId) {

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El perfil del preceptor no existe."
                ));

        if (!perfil.isActivo()) {
            throw new IllegalArgumentException(
                    "El perfil del preceptor está inactivo."
            );
        }

        if (perfil.getRol() != RolUsuario.PRECEPTOR) {
            throw new IllegalArgumentException(
                    "El perfil seleccionado no corresponde a un preceptor."
            );
        }

        if (perfil.getInstitucion() == null
                || !perfil.getInstitucion().getId().equals(institucionId)) {

            throw new IllegalArgumentException(
                    "El preceptor no pertenece a esta institución."
            );
        }

        if (!perfil.getInstitucion().isActiva()) {
            throw new IllegalArgumentException(
                    "La institución del preceptor está inactiva."
            );
        }

        if (perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()) {

            throw new IllegalArgumentException(
                    "La organización del preceptor está inactiva."
            );
        }

        return perfil;
    }

    // --------------------------------------------------
    // VALIDAR GRUPO
    // --------------------------------------------------

    private void validarGrupo(
            GrupoAcademico grupo,
            Long institucionId) {

        if (!grupo.isActivo()) {
            throw new IllegalArgumentException(
                    "El grupo académico está inactivo."
            );
        }

        OfertaEducativa oferta = grupo.getOfertaEducativa();

        if (oferta == null || !oferta.isActiva()) {
            throw new IllegalArgumentException(
                    "La oferta educativa del grupo no existe o está inactiva."
            );
        }

        if (oferta.getInstitucion() == null
                || !oferta.getInstitucion().getId().equals(institucionId)) {

            throw new IllegalArgumentException(
                    "El grupo académico no pertenece a esta institución."
            );
        }
    }

    // --------------------------------------------------
    // VALIDAR PERÍODO LECTIVO
    // --------------------------------------------------

    private void validarPeriodo(
            PeriodoLectivo periodo,
            Long institucionId) {

        OfertaEducativa oferta = periodo.getOfertaEducativa();

        if (oferta == null || !oferta.isActiva()) {
            throw new IllegalArgumentException(
                    "La oferta educativa del período no existe o está inactiva."
            );
        }

        if (oferta.getInstitucion() == null
                || !oferta.getInstitucion().getId().equals(institucionId)) {

            throw new IllegalArgumentException(
                    "El período lectivo no pertenece a esta institución."
            );
        }

        if (periodo.getEstado() == EstadoPeriodoLectivo.CANCELADO
                || periodo.getEstado() == EstadoPeriodoLectivo.FINALIZADO) {

            throw new IllegalArgumentException(
                    "No se pueden crear asignaciones en un período "
                    + "cancelado o finalizado."
            );
        }
    }

    // --------------------------------------------------
    // VALIDAR RELACIÓN ENTRE GRUPO Y PERÍODO
    // --------------------------------------------------

    private void validarRelacionGrupoPeriodo(
            GrupoAcademico grupo,
            PeriodoLectivo periodo) {

        Long ofertaGrupoId = grupo.getOfertaEducativa().getId();
        Long ofertaPeriodoId = periodo.getOfertaEducativa().getId();

        if (!ofertaGrupoId.equals(ofertaPeriodoId)) {
            throw new IllegalArgumentException(
                    "El grupo y el período lectivo deben pertenecer "
                    + "a la misma oferta educativa."
            );
        }
    }

    // --------------------------------------------------
    // VALIDAR FECHA DE INICIO
    // --------------------------------------------------

    private void validarFechaInicio(
            LocalDate fechaInicio,
            PeriodoLectivo periodo) {

        if (fechaInicio.isBefore(periodo.getFechaInicio())
                || fechaInicio.isAfter(periodo.getFechaFin())) {

            throw new IllegalArgumentException(
                    "La fecha de inicio de la asignación debe estar "
                    + "dentro del período lectivo."
            );
        }
    }
}
