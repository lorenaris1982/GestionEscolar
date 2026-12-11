
package ar.codigomariano.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.AsignacionDocente;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionDocente;
import ar.codigomariano.ejemplo1.domain.EstadoInformePedagogico;
import ar.codigomariano.ejemplo1.domain.EstadoIntegracionGrupo;
import ar.codigomariano.ejemplo1.domain.InformePedagogico;
import ar.codigomariano.ejemplo1.domain.Inscripcion;
import ar.codigomariano.ejemplo1.domain.IntegracionGrupoAcademico;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RegistroSeguimiento;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.AsignacionDocenteRepository;
import ar.codigomariano.repository.InformePedagogicoRepository;
import ar.codigomariano.repository.InscripcionRepository;
import ar.codigomariano.repository.IntegracionGrupoAcademicoRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.RegistroSeguimientoRepository;
import ar.codigomariano.ejemplo1.domain.HistorialInformePedagogico;
import ar.codigomariano.ejemplo1.domain.TipoEventoInformePedagogico;
import ar.codigomariano.repository.HistorialInformePedagogicoRepository;

@Service
@Transactional
public class InformePedagogicoService {

    private final InformePedagogicoRepository informeRepository;
    private final InscripcionRepository inscripcionRepository;
    private final IntegracionGrupoAcademicoRepository integracionRepository;
    private final RegistroSeguimientoRepository seguimientoRepository;
    private final AsignacionDocenteRepository asignacionDocenteRepository;
    private final PerfilUsuarioRepository perfilRepository;
    private final HistorialInformePedagogicoRepository historialRepository;

    public InformePedagogicoService(
            InformePedagogicoRepository informeRepository,
            InscripcionRepository inscripcionRepository,
            IntegracionGrupoAcademicoRepository integracionRepository,
            RegistroSeguimientoRepository seguimientoRepository,
            AsignacionDocenteRepository asignacionDocenteRepository,
            PerfilUsuarioRepository perfilRepository,
            HistorialInformePedagogicoRepository historialRepository)
    {

        this.informeRepository = informeRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.integracionRepository = integracionRepository;
        this.seguimientoRepository = seguimientoRepository;
        this.asignacionDocenteRepository = asignacionDocenteRepository;
        this.perfilRepository = perfilRepository;
        this.historialRepository = historialRepository;
    }

    /**
     * Crea un borrador de informe para una inscripción.
     * Cada profesor puede elaborar un informe propio
     * para esa inscripción.
     */
    public InformePedagogico crearBorrador(
            Long inscripcionId,
            Long perfilUsuarioId,
            Long institucionId,
            String titulo,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String fortalezas,
            String avances,
            String aspectosAcompanamiento,
            String conclusiones,
            String recomendaciones) {

        validarDatosObligatorios(
                inscripcionId,
                perfilUsuarioId,
                institucionId
        );

        PerfilUsuario perfil = obtenerPerfil(
                perfilUsuarioId,
                institucionId,
                RolUsuario.PROFESOR
        );

        Inscripcion inscripcion = inscripcionRepository
                .findById(inscripcionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la inscripción del alumno."
                ));

        validarInstitucionInscripcion(inscripcion, institucionId);

        // La restricción es por inscripción y profesor,
        // no por inscripción de manera global.
        if (informeRepository.existsByInscripcionIdAndPerfilUsuarioId(
                inscripcionId,
                perfilUsuarioId)) {

            throw new IllegalArgumentException(
                    "Ya elaboraste un informe pedagógico para esta inscripción."
            );
        }

        if (fechaDesde == null || fechaHasta == null) {
            throw new IllegalArgumentException(
                    "Las fechas del informe son obligatorias."
            );
        }

        if (fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException(
                    "La fecha de inicio no puede ser posterior a la fecha de finalización."
            );
        }

        validarAsignacionDocente(
                perfil,
                inscripcion,
                fechaDesde,
                fechaHasta
        );

        InformePedagogico informe = new InformePedagogico(
                inscripcion,
                perfil,
                titulo,
                fechaDesde,
                fechaHasta,
                LocalDateTime.now()
        );

        informe.setFortalezas(fortalezas);
        informe.setAvances(avances);
        informe.setAspectosAcompanamiento(aspectosAcompanamiento);
        informe.setConclusiones(conclusiones);
        informe.setRecomendaciones(recomendaciones);

        informeRepository.save(informe);

        HistorialInformePedagogico historial =
                new HistorialInformePedagogico(
                        informe,
                        perfil,
                        TipoEventoInformePedagogico.CREACION,
                        "El profesor creó un nuevo informe pedagógico.",
                        LocalDateTime.now()
                );

        historialRepository.save(historial);

        return informe;
    }

    /**
     * Envía un informe a revisión.
     * Solamente el profesor que lo elaboró puede enviarlo.
     */
    public InformePedagogico enviarARevision(
            Long informeId,
            Long perfilUsuarioId,
            Long institucionId) {

        InformePedagogico informe = obtenerInforme(informeId);

        PerfilUsuario perfil = obtenerPerfil(
                perfilUsuarioId,
                institucionId,
                RolUsuario.PROFESOR
        );

        validarInstitucionInscripcion(
                informe.getInscripcion(),
                institucionId
        );

        if (!informe.getPerfilUsuario().getId().equals(perfil.getId())) {
            throw new IllegalArgumentException(
                    "Solamente el profesor que elaboró el informe puede enviarlo a revisión."
            );
        }

        if (informe.getEstado() != EstadoInformePedagogico.BORRADOR) {
            throw new IllegalArgumentException(
                    "Solamente se pueden enviar a revisión informes en estado BORRADOR."
            );
        }

        validarAsignacionDocente(
                perfil,
                informe.getInscripcion(),
                informe.getFechaDesde(),
                informe.getFechaHasta()
        );

        informe.setEstado(EstadoInformePedagogico.EN_REVISION);

        LocalDateTime fechaEnvio = LocalDateTime.now();

        informeRepository.save(informe);

        HistorialInformePedagogico historial =
                new HistorialInformePedagogico(
                        informe,
                        perfil,
                        TipoEventoInformePedagogico.ENVIO_A_REVISION,
                        "El profesor envió el informe pedagógico a revisión.",
                        fechaEnvio
                );

        historialRepository.save(historial);

        return informe;
    }

    /**
     * Aprueba un informe.
     * La aprobación corresponde exclusivamente al DIRECTIVO
     * de la misma institución.
     */
    public InformePedagogico aprobarInforme(
            Long informeId,
            Long perfilUsuarioId,
            Long institucionId) {

        InformePedagogico informe = obtenerInforme(informeId);

        PerfilUsuario directivo = obtenerPerfil(
                perfilUsuarioId,
                institucionId,
                RolUsuario.DIRECTIVO
        );

        validarInstitucionInscripcion(
                informe.getInscripcion(),
                institucionId
        );

        if (informe.getEstado() != EstadoInformePedagogico.EN_REVISION) {
            throw new IllegalArgumentException(
                    "Solamente se pueden aprobar informes que estén EN_REVISION."
            );
        }

        String dniAutor = informe.getPerfilUsuario()
                .getIdentidadUsuario()
                .getDni();

        String dniDirectivo = directivo.getIdentidadUsuario().getDni();

        if (dniAutor.equals(dniDirectivo)) {
            throw new IllegalArgumentException(
                    "El autor del informe no puede aprobar su propio informe."
            );
        }

        LocalDateTime fechaAprobacion = LocalDateTime.now();

        informe.registrarAprobacion(
                directivo,
                fechaAprobacion
        );

        informeRepository.save(informe);

        HistorialInformePedagogico historial =
                new HistorialInformePedagogico(
                        informe,
                        directivo,
                        TipoEventoInformePedagogico.APROBACION,
                        "El Directivo aprobó el informe pedagógico.",
                        fechaAprobacion
                );

        historialRepository.save(historial);

        return informe;
    }

    /**
     * Registra la entrega de un informe pedagógico aprobado.
     * El Directivo que entrega puede ser distinto del que lo aprobó,
     * pero debe ser un perfil activo de la misma institución.
     */
    public InformePedagogico entregarInforme(
            Long informeId,
            Long perfilUsuarioId,
            Long institucionId) {

        InformePedagogico informe = obtenerInforme(informeId);

        PerfilUsuario directivo = obtenerPerfil(
                perfilUsuarioId,
                institucionId,
                RolUsuario.DIRECTIVO
        );

        validarInstitucionInscripcion(
                informe.getInscripcion(),
                institucionId
        );

        if (informe.getEstado() == EstadoInformePedagogico.ENTREGADO) {
            throw new IllegalArgumentException(
                    "El informe pedagógico ya fue entregado."
            );
        }

        if (informe.getEstado() != EstadoInformePedagogico.APROBADO) {
            throw new IllegalArgumentException(
                    "Solamente se pueden entregar informes en estado APROBADO."
            );
        }

        LocalDateTime fechaEntrega = LocalDateTime.now();

        informe.registrarEntrega(
                directivo,
                fechaEntrega
        );

        informeRepository.save(informe);

        HistorialInformePedagogico historial =
                new HistorialInformePedagogico(
                        informe,
                        directivo,
                        TipoEventoInformePedagogico.ENTREGA,
                        "El Directivo registró la entrega del informe pedagógico.",
                        fechaEntrega
                );

        historialRepository.save(historial);

        return informe;
    }

    /**
     * Recupera los antecedentes de seguimiento de todas las
     * integraciones del alumno correspondientes a su inscripción.
     *
     * El profesor debe estar autorizado sobre al menos uno de
     * los grupos por los que pasó el alumno.
     *
     * El DIRECTIVO puede consultar los antecedentes de su institución.
     */
    @Transactional(readOnly = true)
    public List<RegistroSeguimiento> obtenerAntecedentes(
            Long informeId,
            Long perfilUsuarioId,
            Long institucionId) {

        InformePedagogico informe = obtenerInforme(informeId);

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil del usuario."
                ));

        validarPerfilActivo(perfil, institucionId);

        validarInstitucionInscripcion(
                informe.getInscripcion(),
                institucionId
        );

        if (perfil.getRol() == RolUsuario.PROFESOR) {

            validarAsignacionDocente(
                    perfil,
                    informe.getInscripcion(),
                    informe.getFechaDesde(),
                    informe.getFechaHasta()
            );

        } else if (perfil.getRol() != RolUsuario.DIRECTIVO) {

            throw new IllegalArgumentException(
                    "El perfil no tiene permisos para consultar los antecedentes pedagógicos."
            );
        }

        List<IntegracionGrupoAcademico> integraciones =
                integracionRepository
                        .findByInscripcionIdOrderByFechaIngresoAscIdAsc(
                                informe.getInscripcion().getId()
                        );

        List<RegistroSeguimiento> antecedentes = new ArrayList<>();

        for (IntegracionGrupoAcademico integracion : integraciones) {

            if (integracion.getEstado() == EstadoIntegracionGrupo.ANULADA) {
                continue;
            }

            List<RegistroSeguimiento> registros =
                    seguimientoRepository
                            .findByIntegracionGrupoAcademicoIdOrderByFechaDesc(
                                    integracion.getId()
                            );

            antecedentes.addAll(registros);
        }

        return antecedentes;
    }

    /**
     * Consulta los informes de una institución.
     * Solamente el DIRECTIVO puede realizar esta consulta.
     */
    @Transactional(readOnly = true)
    public List<InformePedagogico> listarPorInstitucion(
            Long perfilUsuarioId,
            Long institucionId) {

        obtenerPerfil(
                perfilUsuarioId,
                institucionId,
                RolUsuario.DIRECTIVO
        );

        return informeRepository
                .findByInscripcionAlumnoPerfilUsuarioInstitucionIdOrderByFechaElaboracionDesc(
                        institucionId
                );
    }

    /**
     * Recupera un informe y verifica que exista.
     */
    private InformePedagogico obtenerInforme(Long informeId) {

        if (informeId == null) {
            throw new IllegalArgumentException(
                    "El identificador del informe es obligatorio."
            );
        }

        return informeRepository.findById(informeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el informe pedagógico."
                ));
    }

    /**
     * Recupera un perfil, verifica que esté activo,
     * que tenga el rol esperado y que pertenezca
     * a la institución indicada.
     */
    private PerfilUsuario obtenerPerfil(
            Long perfilUsuarioId,
            Long institucionId,
            RolUsuario rolEsperado) {

        if (perfilUsuarioId == null || institucionId == null) {
            throw new IllegalArgumentException(
                    "Faltan datos del perfil o de la institución."
            );
        }

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil del usuario."
                ));

        validarPerfilActivo(perfil, institucionId);

        if (perfil.getRol() != rolEsperado) {
            throw new IllegalArgumentException(
                    "El perfil no tiene el rol requerido para esta operación."
            );
        }

        return perfil;
    }

    /**
     * Valida el estado y el ámbito institucional del perfil.
     */
    private void validarPerfilActivo(
            PerfilUsuario perfil,
            Long institucionId) {

        if (!perfil.isActivo()) {
            throw new IllegalArgumentException(
                    "El perfil está inactivo."
            );
        }

        if (perfil.getInstitucion() == null
                || !institucionId.equals(perfil.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "El perfil no pertenece a la institución indicada."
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
    }

    /**
     * Verifica que la inscripción pertenezca a la institución.
     */
    private void validarInstitucionInscripcion(
            Inscripcion inscripcion,
            Long institucionId) {

        if (inscripcion == null
                || inscripcion.getAlumno() == null
                || inscripcion.getAlumno().getPerfilUsuario() == null
                || inscripcion.getAlumno().getPerfilUsuario()
                        .getInstitucion() == null) {

            throw new IllegalArgumentException(
                    "La inscripción no tiene un alumno institucional válido."
            );
        }

        Long institucionAlumno = inscripcion.getAlumno()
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
     * Comprueba que el profesor tenga una asignación docente ACTIVA
     * en alguno de los grupos por los que pasó el alumno durante
     * el período y dentro del rango temporal del informe.
     */
    private void validarAsignacionDocente(
            PerfilUsuario perfil,
            Inscripcion inscripcion,
            LocalDate fechaDesde,
            LocalDate fechaHasta) {

        if (perfil.getRol() != RolUsuario.PROFESOR) {
            throw new IllegalArgumentException(
                    "El perfil no corresponde a un profesor."
            );
        }

        if (fechaDesde == null || fechaHasta == null) {
            throw new IllegalArgumentException(
                    "El rango de fechas del informe es obligatorio."
            );
        }

        List<IntegracionGrupoAcademico> integraciones =
                integracionRepository
                        .findByInscripcionIdOrderByFechaIngresoAscIdAsc(
                                inscripcion.getId()
                        );

        List<AsignacionDocente> asignaciones =
                asignacionDocenteRepository
                        .findByProfesorPerfilUsuarioInstitucionId(
                                perfil.getInstitucion().getId()
                        );

        boolean autorizado = asignaciones.stream().anyMatch(asignacion -> {

            if (asignacion.getEstado()
                    != EstadoAsignacionDocente.ACTIVA) {
                return false;
            }

            if (asignacion.getProfesor() == null
                    || asignacion.getProfesor().getPerfilUsuario() == null
                    || !perfil.getId().equals(
                            asignacion.getProfesor()
                                    .getPerfilUsuario().getId())) {
                return false;
            }

            if (asignacion.getPeriodoLectivo() == null
                    || !inscripcion.getPeriodoLectivo().getId().equals(
                            asignacion.getPeriodoLectivo().getId())) {
                return false;
            }

            for (IntegracionGrupoAcademico integracion : integraciones) {

                if (integracion.getEstado()
                        == EstadoIntegracionGrupo.ANULADA) {
                    continue;
                }

                if (integracion.getGrupoAcademico() == null
                        || asignacion.getGrupoAcademico() == null
                        || !integracion.getGrupoAcademico().getId().equals(
                                asignacion.getGrupoAcademico().getId())) {
                    continue;
                }

                if (integracion.getFechaIngreso() == null) {
                    continue;
                }

                LocalDate finIntegracion = integracion.getFechaEgreso();

                boolean integracionCoincide =
                        !integracion.getFechaIngreso().isAfter(fechaHasta)
                        && (finIntegracion == null
                            || !finIntegracion.isBefore(fechaDesde));

                boolean asignacionCoincide =
                        !asignacion.getFechaInicio().isAfter(fechaHasta)
                        && (asignacion.getFechaFin() == null
                            || !asignacion.getFechaFin().isBefore(fechaDesde));

                if (integracionCoincide && asignacionCoincide) {
                    return true;
                }
            }

            return false;
        });

        if (!autorizado) {
            throw new IllegalArgumentException(
                    "El profesor no tiene una asignación docente activa y vigente en los grupos del alumno para el período del informe."
            );
        }
    }

    private void validarDatosObligatorios(
            Long inscripcionId,
            Long perfilUsuarioId,
            Long institucionId) {

        if (inscripcionId == null
                || perfilUsuarioId == null
                || institucionId == null) {

            throw new IllegalArgumentException(
                    "Faltan datos obligatorios para elaborar el informe."
            );
        }
    }

    /**
     * Lista los informes elaborados por un profesor.
     * Solamente permite consultar los informes propios.
     */
    @Transactional(readOnly = true)
    public List<InformePedagogico> listarInformesDelProfesor(
            Long perfilUsuarioId,
            Long institucionId) {

        obtenerPerfil(
                perfilUsuarioId,
                institucionId,
                RolUsuario.PROFESOR
        );

        return informeRepository
                .findByPerfilUsuarioIdOrderByFechaElaboracionDesc(
                        perfilUsuarioId
                );
    }

    /**
     * Lista las inscripciones para las que un profesor
     * tiene una asignación docente ACTIVA y vigente.
     *
     * Excluye solamente las inscripciones para las que
     * ese mismo profesor ya elaboró un informe.
     */
    @Transactional(readOnly = true)
    public List<Inscripcion> listarInscripcionesHabilitadas(
            Long perfilUsuarioId,
            Long institucionId) {

        PerfilUsuario perfil = obtenerPerfil(
                perfilUsuarioId,
                institucionId,
                RolUsuario.PROFESOR
        );

        List<AsignacionDocente> asignaciones =
                asignacionDocenteRepository
                        .findByProfesorPerfilUsuarioInstitucionId(
                                institucionId
                        );

        Set<Long> inscripcionesAutorizadas = new HashSet<>();

        for (AsignacionDocente asignacion : asignaciones) {

            if (asignacion.getEstado()
                    != EstadoAsignacionDocente.ACTIVA) {
                continue;
            }

            if (asignacion.getProfesor() == null
                    || asignacion.getProfesor().getPerfilUsuario() == null
                    || !perfil.getId().equals(
                            asignacion.getProfesor()
                                    .getPerfilUsuario().getId())) {
                continue;
            }

            if (asignacion.getGrupoAcademico() == null
                    || asignacion.getPeriodoLectivo() == null
                    || asignacion.getFechaInicio() == null) {
                continue;
            }

            List<IntegracionGrupoAcademico> integraciones =
                    integracionRepository
                            .findByGrupoAcademicoIdAndInscripcionPeriodoLectivoId(
                                    asignacion.getGrupoAcademico().getId(),
                                    asignacion.getPeriodoLectivo().getId()
                            );

            for (IntegracionGrupoAcademico integracion : integraciones) {

                if (integracion.getEstado()
                        == EstadoIntegracionGrupo.ANULADA) {
                    continue;
                }

                if (integracion.getFechaIngreso() == null
                        || integracion.getInscripcion() == null) {
                    continue;
                }

                // Comprueba que la integración y la asignación
                // coincidan temporalmente.
                boolean coincideTemporalmente =
                        !integracion.getFechaIngreso().isAfter(
                                asignacion.getFechaFin() != null
                                        ? asignacion.getFechaFin()
                                        : LocalDate.MAX
                        )
                        && (integracion.getFechaEgreso() == null
                            || !integracion.getFechaEgreso().isBefore(
                                    asignacion.getFechaInicio()
                            ));

                if (!coincideTemporalmente) {
                    continue;
                }

                Inscripcion inscripcion = integracion.getInscripcion();

                validarInstitucionInscripcion(
                        inscripcion,
                        institucionId
                );

                // Si otro profesor elaboró el informe,
                // esta inscripción sigue habilitada.
                // Solo se excluye si ya existe uno de este profesor.
                if (informeRepository.existsByInscripcionIdAndPerfilUsuarioId(
                        inscripcion.getId(),
                        perfil.getId())) {
                    continue;
                }

                inscripcionesAutorizadas.add(inscripcion.getId());
            }
        }

        List<Inscripcion> resultado = new ArrayList<>();

        for (Inscripcion inscripcion :
                inscripcionRepository.findAllById(inscripcionesAutorizadas)) {

            resultado.add(inscripcion);
        }

        return resultado;
    }
    
    /**
     * Devuelve un informe al profesor para que realice correcciones.
     * La devolución no crea otro informe: modifica el estado del existente
     * y registra el evento en el historial.
     */
    public InformePedagogico devolverInforme(
            Long informeId,
            Long perfilUsuarioId,
            Long institucionId,
            String observaciones) {

        if (observaciones == null || observaciones.isBlank()) {
            throw new IllegalArgumentException(
                    "El motivo de la devolución es obligatorio."
            );
        }

        InformePedagogico informe = obtenerInforme(informeId);

        PerfilUsuario directivo = obtenerPerfil(
                perfilUsuarioId,
                institucionId,
                RolUsuario.DIRECTIVO
        );

        validarInstitucionInscripcion(
                informe.getInscripcion(),
                institucionId
        );

        if (informe.getEstado() != EstadoInformePedagogico.EN_REVISION) {
            throw new IllegalArgumentException(
                    "Solamente se pueden devolver informes que estén EN_REVISION."
            );
        }

        informe.setEstado(EstadoInformePedagogico.DEVUELTO);

        informeRepository.save(informe);

        HistorialInformePedagogico evento =
                new HistorialInformePedagogico(
                        informe,
                        directivo,
                        TipoEventoInformePedagogico.DEVOLUCION,
                        observaciones.trim(),
                        LocalDateTime.now()
                );

        historialRepository.save(evento);

        return informe;
    }


    /**
     * Permite al profesor autor corregir el mismo informe que fue devuelto.
     * No crea un registro nuevo ni modifica su autoría.
     */
    public InformePedagogico editarInformeDevuelto(
            Long informeId,
            Long perfilUsuarioId,
            Long institucionId,
            String titulo,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String fortalezas,
            String avances,
            String aspectosAcompanamiento,
            String conclusiones,
            String recomendaciones) {

        InformePedagogico informe = obtenerInforme(informeId);

        PerfilUsuario profesor = obtenerPerfil(
                perfilUsuarioId,
                institucionId,
                RolUsuario.PROFESOR
        );

        validarInstitucionInscripcion(
                informe.getInscripcion(),
                institucionId
        );

        if (!informe.getPerfilUsuario().getId().equals(profesor.getId())) {
            throw new IllegalArgumentException(
                    "Solamente el profesor autor puede corregir este informe."
            );
        }

        if (informe.getEstado() != EstadoInformePedagogico.DEVUELTO) {
            throw new IllegalArgumentException(
                    "Solamente se pueden editar informes que estén DEVUELTO."
            );
        }

        if (fechaDesde == null || fechaHasta == null) {
            throw new IllegalArgumentException(
                    "Las fechas del informe son obligatorias."
            );
        }

        if (fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException(
                    "La fecha de inicio no puede ser posterior a la fecha de finalización."
            );
        }

        validarAsignacionDocente(
                profesor,
                informe.getInscripcion(),
                fechaDesde,
                fechaHasta
        );

        informe.setTitulo(titulo);
        informe.setFechaDesde(fechaDesde);
        informe.setFechaHasta(fechaHasta);
        informe.setFortalezas(fortalezas);
        informe.setAvances(avances);
        informe.setAspectosAcompanamiento(aspectosAcompanamiento);
        informe.setConclusiones(conclusiones);
        informe.setRecomendaciones(recomendaciones);

        return informeRepository.save(informe);
    }


    /**
     * Reenvía a revisión el mismo informe corregido.
     * Conserva el historial de devoluciones y reenvíos.
     */
    public InformePedagogico reenviarARevision(
            Long informeId,
            Long perfilUsuarioId,
            Long institucionId,
            String observaciones) {

        InformePedagogico informe = obtenerInforme(informeId);

        PerfilUsuario profesor = obtenerPerfil(
                perfilUsuarioId,
                institucionId,
                RolUsuario.PROFESOR
        );

        validarInstitucionInscripcion(
                informe.getInscripcion(),
                institucionId
        );

        if (!informe.getPerfilUsuario().getId().equals(profesor.getId())) {
            throw new IllegalArgumentException(
                    "Solamente el profesor autor puede reenviar el informe."
            );
        }

        if (informe.getEstado() != EstadoInformePedagogico.DEVUELTO) {
            throw new IllegalArgumentException(
                    "Solamente se pueden reenviar informes que estén DEVUELTO."
            );
        }

        validarAsignacionDocente(
                profesor,
                informe.getInscripcion(),
                informe.getFechaDesde(),
                informe.getFechaHasta()
        );

        informe.setEstado(EstadoInformePedagogico.EN_REVISION);

        informeRepository.save(informe);

        String detalle = (observaciones == null || observaciones.isBlank())
                ? "El profesor reenvió el informe corregido para una nueva revisión."
                : observaciones.trim();

        HistorialInformePedagogico evento =
                new HistorialInformePedagogico(
                        informe,
                        profesor,
                        TipoEventoInformePedagogico.REENVIO,
                        detalle,
                        LocalDateTime.now()
                );

        historialRepository.save(evento);

        return informe;
    }


    /**
     * Recupera un informe devuelto para que solamente su profesor autor
     * pueda abrir el formulario de corrección.
     */
    @Transactional(readOnly = true)
    public InformePedagogico obtenerInformeDevueltoParaEditar(
            Long informeId, Long perfilUsuarioId, Long institucionId) {

        InformePedagogico informe = obtenerInforme(informeId);
        PerfilUsuario profesor = obtenerPerfil(
                perfilUsuarioId, institucionId, RolUsuario.PROFESOR);
        validarInstitucionInscripcion(informe.getInscripcion(), institucionId);

        if (!informe.getPerfilUsuario().getId().equals(profesor.getId())) {
            throw new IllegalArgumentException(
                    "Solamente el profesor autor puede corregir este informe.");
        }
        if (informe.getEstado() != EstadoInformePedagogico.DEVUELTO) {
            throw new IllegalArgumentException(
                    "El informe no se encuentra devuelto para corrección.");
        }
        return informe;
    }

    /**
     * Consulta el historial de devoluciones y reenvíos.
     * Solo pueden consultarlo el profesor autor y el Directivo
     * de la institución correspondiente.
     */
    @Transactional(readOnly = true)
    public List<HistorialInformePedagogico> listarHistorial(
            Long informeId,
            Long perfilUsuarioId,
            Long institucionId) {

        InformePedagogico informe = obtenerInforme(informeId);

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil del usuario."
                ));

        validarPerfilActivo(perfil, institucionId);

        validarInstitucionInscripcion(
                informe.getInscripcion(),
                institucionId
        );

        boolean esAutor = perfil.getRol() == RolUsuario.PROFESOR
                && informe.getPerfilUsuario().getId().equals(perfil.getId());

        boolean esDirectivo = perfil.getRol() == RolUsuario.DIRECTIVO;

        if (!esAutor && !esDirectivo) {
            throw new IllegalArgumentException(
                    "El perfil no tiene permisos para consultar el historial."
            );
        }

        return historialRepository
                .findByInformeIdOrderByFechaEventoAsc(informeId);
    }
    
    /**
     * Recupera un informe completo para su consulta.
     * Autoriza al Directivo de la institución y al Profesor autor.
     */
    @Transactional(readOnly = true)
    public InformePedagogico obtenerInformeParaConsultar(
            Long informeId,
            Long perfilUsuarioId,
            Long institucionId) {

        InformePedagogico informe = obtenerInforme(informeId);

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil del usuario."
                ));

        validarPerfilActivo(perfil, institucionId);

        validarInstitucionInscripcion(
                informe.getInscripcion(),
                institucionId
        );

        boolean esDirectivo =
                perfil.getRol() == RolUsuario.DIRECTIVO;

        boolean esProfesorAutor =
                perfil.getRol() == RolUsuario.PROFESOR
                && informe.getPerfilUsuario().getId()
                        .equals(perfil.getId());

        if (!esDirectivo && !esProfesorAutor) {
            throw new IllegalArgumentException(
                    "No tenés autorización para consultar este informe."
            );
        }

        return informe;
    }
}



