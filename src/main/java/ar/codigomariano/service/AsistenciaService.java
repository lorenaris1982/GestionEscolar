
package ar.codigomariano.service;

import java.time.LocalDate;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Asistencia;
import ar.codigomariano.ejemplo1.domain.AsignacionPreceptor;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionPreceptor;
import ar.codigomariano.ejemplo1.domain.EstadoAsistencia;
import ar.codigomariano.ejemplo1.domain.EstadoIntegracionGrupo;
import ar.codigomariano.ejemplo1.domain.IntegracionGrupoAcademico;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.AsistenciaRepository;
import ar.codigomariano.repository.AsignacionPreceptorRepository;
import ar.codigomariano.repository.IntegracionGrupoAcademicoRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;


@Service
@Transactional
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final AsignacionPreceptorRepository asignacionPreceptorRepository;
    private final IntegracionGrupoAcademicoRepository integracionRepository;
    private final PerfilUsuarioRepository perfilRepository;

    public AsistenciaService(
            AsistenciaRepository asistenciaRepository,
            AsignacionPreceptorRepository asignacionPreceptorRepository,
            IntegracionGrupoAcademicoRepository integracionRepository,
            PerfilUsuarioRepository perfilRepository) {

        this.asistenciaRepository = asistenciaRepository;
        this.asignacionPreceptorRepository = asignacionPreceptorRepository;
        this.integracionRepository = integracionRepository;
        this.perfilRepository = perfilRepository;
        
        
    }

    /**
     * Registra la asistencia de un alumno en una fecha determinada.
     */
    public Asistencia registrarAsistencia(
            Long integracionId,
            LocalDate fecha,
            EstadoAsistencia estado,
            String observacion,
            Long perfilUsuarioId,
            Long institucionId) {

        if (integracionId == null
                || perfilUsuarioId == null
                || institucionId == null) {

            throw new IllegalArgumentException(
                    "Faltan datos obligatorios para registrar la asistencia."
            );
        }

        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha de asistencia es obligatoria."
            );
        }

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado de asistencia es obligatorio."
            );
        }

        PerfilUsuario perfil = obtenerPerfilPreceptor(
                perfilUsuarioId,
                institucionId
        );

        IntegracionGrupoAcademico integracion =
                integracionRepository.findById(integracionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la integración del alumno."
                ));

        validarInstitucionIntegracion(integracion, institucionId);

        validarIntegracionEnFecha(integracion, fecha);

        validarAsignacionPreceptor(
                perfil,
                integracion,
                fecha
        );

        if (asistenciaRepository.existsByIntegracionGrupoAcademicoIdAndFecha(
                integracionId,
                fecha)) {

            throw new IllegalArgumentException(
                    "Ya existe una asistencia registrada para este alumno en esa fecha."
            );
        }

        Asistencia asistencia = new Asistencia(
                integracion,
                fecha,
                estado,
                perfil,
                LocalDateTime.now()
        );

        asistencia.setObservacion(observacion);

        return asistenciaRepository.save(asistencia);
    }

    /**
     * Recupera y valida el perfil institucional del preceptor.
     */
    private PerfilUsuario obtenerPerfilPreceptor(
            Long perfilUsuarioId,
            Long institucionId) {

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil del preceptor."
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
                || !institucionId.equals(perfil.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "El preceptor no pertenece a la institución indicada."
            );
        }

        if (!perfil.getInstitucion().isActiva()) {
            throw new IllegalArgumentException(
                    "La institución está inactiva."
            );
        }

        if (perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()) {

            throw new IllegalArgumentException(
                    "La organización está inactiva."
            );
        }

        return perfil;
    }

    /**
     * Comprueba que la integración pertenezca a la institución.
     */
    private void validarInstitucionIntegracion(
            IntegracionGrupoAcademico integracion,
            Long institucionId) {

        if (integracion.getInscripcion() == null
                || integracion.getInscripcion().getAlumno() == null
                || integracion.getInscripcion().getAlumno()
                        .getPerfilUsuario() == null
                || integracion.getInscripcion().getAlumno()
                        .getPerfilUsuario().getInstitucion() == null) {

            throw new IllegalArgumentException(
                    "La integración no tiene un alumno institucional válido."
            );
        }

        Long institucionAlumno = integracion.getInscripcion()
                .getAlumno()
                .getPerfilUsuario()
                .getInstitucion()
                .getId();

        if (!institucionId.equals(institucionAlumno)) {
            throw new IllegalArgumentException(
                    "El alumno no pertenece a la institución autorizada."
            );
        }
    }

    /**
     * Comprueba que el alumno haya pertenecido al grupo
     * durante la fecha de asistencia.
     */
    private void validarIntegracionEnFecha(
            IntegracionGrupoAcademico integracion,
            LocalDate fecha) {

        if (integracion.getEstado() == EstadoIntegracionGrupo.ANULADA) {
            throw new IllegalArgumentException(
                    "No se puede registrar asistencia sobre una integración anulada."
            );
        }

        if (fecha.isBefore(integracion.getFechaIngreso())) {
            throw new IllegalArgumentException(
                    "La fecha es anterior al ingreso del alumno al grupo."
            );
        }

        if (integracion.getFechaEgreso() != null
                && fecha.isAfter(integracion.getFechaEgreso())) {

            throw new IllegalArgumentException(
                    "La fecha es posterior al egreso del alumno del grupo."
            );
        }
    }

    /**
     * Comprueba que el preceptor tenga una asignación activa
     * para ese grupo, período y fecha.
     */
    private void validarAsignacionPreceptor(
            PerfilUsuario perfil,
            IntegracionGrupoAcademico integracion,
            LocalDate fecha) {

        Long grupoId = integracion.getGrupoAcademico().getId();

        Long periodoId = integracion.getInscripcion()
                .getPeriodoLectivo()
                .getId();

        List<AsignacionPreceptor> asignaciones =
                asignacionPreceptorRepository.findByPerfilUsuarioId(
                        perfil.getId()
                );

        boolean autorizado = asignaciones.stream().anyMatch(asignacion -> {

            if (asignacion.getEstado()
                    != EstadoAsignacionPreceptor.ACTIVA) {
                return false;
            }

            if (!grupoId.equals(asignacion.getGrupoAcademico().getId())) {
                return false;
            }

            if (!periodoId.equals(asignacion.getPeriodoLectivo().getId())) {
                return false;
            }

            if (fecha.isBefore(asignacion.getFechaInicio())) {
                return false;
            }

            return asignacion.getFechaFin() == null
                    || !fecha.isAfter(asignacion.getFechaFin());
        });

        if (!autorizado) {
            throw new IllegalArgumentException(
                    "El preceptor no tiene una asignación activa y vigente para este grupo y período lectivo."
            );
        }
    }

    /**
     * Consulta las asistencias de una integración.
     */
    @Transactional(readOnly = true)
    public List<Asistencia> listarPorIntegracion(
            Long integracionId,
            Long institucionId) {

        IntegracionGrupoAcademico integracion =
                integracionRepository.findById(integracionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la integración."
                ));

        validarInstitucionIntegracion(integracion, institucionId);

        return asistenciaRepository.findByIntegracionGrupoAcademicoId(
                integracionId
        );
    }
    
    @Transactional(readOnly = true)
    public List<IntegracionGrupoAcademico> obtenerNominaDiaria(
            Long grupoId,
            Long periodoId,
            LocalDate fecha,
            Long perfilUsuarioId,
            Long institucionId) {

        if (grupoId == null || periodoId == null
                || fecha == null || perfilUsuarioId == null
                || institucionId == null) {
            throw new IllegalArgumentException(
                    "Faltan datos para consultar la nómina."
            );
        }

        PerfilUsuario perfil = obtenerPerfilPreceptor(
                perfilUsuarioId, institucionId
        );

        List<AsignacionPreceptor> asignaciones =
                asignacionPreceptorRepository.findByPerfilUsuarioId(
                        perfil.getId()
                );

        boolean autorizado = asignaciones.stream().anyMatch(a ->
                a.getEstado() == EstadoAsignacionPreceptor.ACTIVA
                && a.getGrupoAcademico().getId().equals(grupoId)
                && a.getPeriodoLectivo().getId().equals(periodoId)
                && !fecha.isBefore(a.getFechaInicio())
                && (a.getFechaFin() == null
                    || !fecha.isAfter(a.getFechaFin()))
        );

        if (!autorizado) {
            throw new IllegalArgumentException(
                    "No tenés una asignación activa para este grupo y fecha."
            );
        }

        List<IntegracionGrupoAcademico> integraciones =
                integracionRepository
                        .findByGrupoAcademicoIdAndInscripcionPeriodoLectivoId(
                                grupoId, periodoId
                        );

        List<IntegracionGrupoAcademico> nomina = new ArrayList<>();

        for (IntegracionGrupoAcademico integracion : integraciones) {

            if (integracion.getEstado() == EstadoIntegracionGrupo.ANULADA) {
                continue;
            }

            if (fecha.isBefore(integracion.getFechaIngreso())) {
                continue;
            }

            if (integracion.getFechaEgreso() != null
                    && fecha.isAfter(integracion.getFechaEgreso())) {
                continue;
            }

            validarInstitucionIntegracion(integracion, institucionId);

            nomina.add(integracion);
        }

        return nomina;
    }
    
    public List<Asistencia> registrarAsistenciaGrupal(
            Long grupoId,
            Long periodoId,
            LocalDate fecha,
            Map<Long, EstadoAsistencia> estados,
            Map<Long, String> observaciones,
            Long perfilUsuarioId,
            Long institucionId) {

        if (estados == null || estados.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debés indicar la asistencia de los alumnos."
            );
        }

        List<IntegracionGrupoAcademico> nomina =
                obtenerNominaDiaria(
                        grupoId,
                        periodoId,
                        fecha,
                        perfilUsuarioId,
                        institucionId
                );

        Set<Long> integracionesEsperadas = new HashSet<>();

        for (IntegracionGrupoAcademico integracion : nomina) {
            integracionesEsperadas.add(integracion.getId());
        }

        if (!integracionesEsperadas.equals(estados.keySet())) {
            throw new IllegalArgumentException(
                    "La nómina enviada no coincide con los alumnos habilitados para esa fecha."
            );
        }

        List<Asistencia> nuevasAsistencias = new ArrayList<>();
        
        PerfilUsuario perfil = obtenerPerfilPreceptor(
                perfilUsuarioId,
                institucionId
        );


        for (IntegracionGrupoAcademico integracion : nomina) {

            EstadoAsistencia estado = estados.get(integracion.getId());

            if (estado == null) {
                throw new IllegalArgumentException(
                        "Todos los alumnos deben tener un estado de asistencia."
                );
            }
            
           
            validarIntegracionEnFecha(integracion, fecha);

            validarAsignacionPreceptor(
                  perfil,
                    integracion,
                    fecha
            );

            if (asistenciaRepository
                    .existsByIntegracionGrupoAcademicoIdAndFecha(
                            integracion.getId(), fecha)) {

                throw new IllegalArgumentException(
                        "Ya existe una asistencia registrada para uno o más alumnos en esa fecha."
                );
            }

            Asistencia asistencia = new Asistencia(
                    integracion,
                    fecha,
                    estado,
                    perfilRepository.findById(perfilUsuarioId)
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "No se encontró el perfil del preceptor."
                            )),
                    LocalDateTime.now()
            );

            asistencia.setObservacion(
                    observaciones != null
                            ? observaciones.get(integracion.getId())
                            : null
            );

            nuevasAsistencias.add(asistencia);
        }

        return asistenciaRepository.saveAll(nuevasAsistencias);
    }
    
    @Transactional(readOnly = true)
    public Map<Long, Asistencia> obtenerAsistenciasDiarias(
            Long grupoId,
            Long periodoId,
            LocalDate fecha,
            Long perfilUsuarioId,
            Long institucionId) {

        // Primero valida que el preceptor tenga autorización
        // para consultar ese grupo, período y fecha.
        List<IntegracionGrupoAcademico> nomina =
                obtenerNominaDiaria(
                        grupoId,
                        periodoId,
                        fecha,
                        perfilUsuarioId,
                        institucionId
                );

        Map<Long, Asistencia> asistencias = new HashMap<>();

        // Recupera los registros existentes del grupo y fecha.
        List<Asistencia> registros =
                asistenciaRepository
                        .findByIntegracionGrupoAcademicoGrupoAcademicoIdAndFecha(
                                grupoId,
                                fecha
                        );

        for (Asistencia asistencia : registros) {

            Long integracionId =
                    asistencia.getIntegracionGrupoAcademico().getId();

            boolean perteneceANomina = nomina.stream()
                    .anyMatch(integracion ->
                            integracion.getId().equals(integracionId)
                    );

            if (perteneceANomina) {
                asistencias.put(integracionId, asistencia);
            }
        }

        return asistencias;
    }
}
