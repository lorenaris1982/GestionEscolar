
package ar.codigomariano.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.ConfiguracionEvaluacion;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.NivelEducativo;
import ar.codigomariano.ejemplo1.domain.TipoEscalaCalificacion;

import ar.codigomariano.repository.ConfiguracionEvaluacionRepository;
import ar.codigomariano.repository.InstitucionRepository;

@Service
@Transactional
public class ConfiguracionEvaluacionService {

    private final ConfiguracionEvaluacionRepository configuracionRepository;
    private final InstitucionRepository institucionRepository;

    public ConfiguracionEvaluacionService(
            ConfiguracionEvaluacionRepository configuracionRepository,
            InstitucionRepository institucionRepository) {

        this.configuracionRepository = configuracionRepository;
        this.institucionRepository = institucionRepository;
    }

    // =====================================================
    // LISTAR CONFIGURACIONES ACTIVAS DE UNA INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<ConfiguracionEvaluacion> listarActivas(
            Long institucionId) {

        validarInstitucionActiva(institucionId);

        return configuracionRepository
                .findByInstitucionIdAndActivaTrue(institucionId);
    }

    // =====================================================
    // LISTAR TODAS LAS CONFIGURACIONES DE UNA INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<ConfiguracionEvaluacion> listarTodas(
            Long institucionId) {

        validarInstitucionActiva(institucionId);

        return configuracionRepository
                .findByInstitucionId(institucionId);
    }

    // =====================================================
    // OBTENER UNA CONFIGURACIÓN DENTRO DE LA INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public ConfiguracionEvaluacion obtenerConfiguracion(
            Long configuracionId,
            Long institucionId) {

        validarInstitucionActiva(institucionId);

        if (configuracionId == null) {
            throw new IllegalArgumentException(
                    "La configuración es obligatoria."
            );
        }

        ConfiguracionEvaluacion configuracion =
                configuracionRepository.findById(configuracionId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "La configuración no existe."
                        ));

        if (configuracion.getInstitucion() == null
                || !configuracion.getInstitucion().getId()
                        .equals(institucionId)) {

            throw new IllegalArgumentException(
                    "La configuración no pertenece a tu institución."
            );
        }

        return configuracion;
    }

    // =====================================================
    // REGISTRAR CONFIGURACIÓN
    // =====================================================

    public ConfiguracionEvaluacion registrarConfiguracion(
            NivelEducativo nivelEducativo,
            String nombre,
            TipoEscalaCalificacion tipoEscala,
            BigDecimal notaMinima,
            BigDecimal notaMaxima,
            BigDecimal notaAprobacion,
            boolean permiteDecimales,
            LocalDate fechaVigenciaDesde,
            LocalDate fechaVigenciaHasta,
            Long institucionId) {

        Institucion institucion =
                validarInstitucionActiva(institucionId);

        if (nivelEducativo == null) {
            throw new IllegalArgumentException(
                    "Debés seleccionar un nivel educativo."
            );
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la configuración es obligatorio."
            );
        }

        String nombreNormalizado = nombre.trim();

        if (configuracionRepository
                .existsByInstitucionIdAndNivelEducativoAndNombreIgnoreCase(
                        institucionId,
                        nivelEducativo,
                        nombreNormalizado)) {

            throw new IllegalArgumentException(
                    "Ya existe una configuración con ese nombre "
                    + "para el nivel educativo seleccionado."
            );
        }

        if (tipoEscala == null) {
            throw new IllegalArgumentException(
                    "Debés seleccionar un tipo de escala."
            );
        }

        ConfiguracionEvaluacion configuracion =
                new ConfiguracionEvaluacion(
                        institucion,
                        nivelEducativo,
                        nombreNormalizado,
                        tipoEscala,
                        fechaVigenciaDesde
                );

        // Configurar primero esta opción para que las
        // validaciones numéricas respeten la elección del usuario.

        configuracion.setPermiteDecimales(permiteDecimales);
        configuracion.setNotaMinima(notaMinima);
        configuracion.setNotaMaxima(notaMaxima);
        configuracion.setNotaAprobacion(notaAprobacion);
        configuracion.setFechaVigenciaHasta(fechaVigenciaHasta);

        // Validación integral de la configuración.

        configuracion.validarConfiguracionCompleta();

        // Evitar superposición con otras configuraciones activas
        // del mismo nivel educativo e institución.

        validarSinSuperposicion(
                nivelEducativo,
                configuracion.getFechaVigenciaDesde(),
                configuracion.getFechaVigenciaHasta(),
                institucionId,
                null
        );

        configuracion.setActiva(true);

        return configuracionRepository.save(configuracion);
    }

    // =====================================================
    // DESACTIVAR CONFIGURACIÓN
    // =====================================================

    public void desactivarConfiguracion(
            Long configuracionId,
            Long institucionId) {

        ConfiguracionEvaluacion configuracion =
                obtenerConfiguracion(configuracionId, institucionId);

        if (!configuracion.isActiva()) {
            throw new IllegalArgumentException(
                    "La configuración ya está desactivada."
            );
        }

        configuracion.setActiva(false);

        configuracionRepository.save(configuracion);
    }

    // =====================================================
    // REACTIVAR CONFIGURACIÓN
    // =====================================================

    public void reactivarConfiguracion(
            Long configuracionId,
            Long institucionId) {

        ConfiguracionEvaluacion configuracion =
                obtenerConfiguracion(configuracionId, institucionId);

        if (configuracion.isActiva()) {
            throw new IllegalArgumentException(
                    "La configuración ya está activa."
            );
        }

        // Verificar que los datos de la configuración sigan siendo válidos.

        configuracion.validarConfiguracionCompleta();

        // Verificar que su vigencia no se superponga con otra
        // configuración activa del mismo nivel educativo.

        validarSinSuperposicion(
                configuracion.getNivelEducativo(),
                configuracion.getFechaVigenciaDesde(),
                configuracion.getFechaVigenciaHasta(),
                institucionId,
                configuracion.getId()
        );

        configuracion.setActiva(true);

        configuracionRepository.save(configuracion);
    }

    // =====================================================
    // VALIDAR QUE NO EXISTAN VIGENCIAS SUPERPUESTAS
    // =====================================================

    private void validarSinSuperposicion(
            NivelEducativo nivelEducativo,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long institucionId,
            Long configuracionExcluirId) {

        List<ConfiguracionEvaluacion> configuraciones =
                configuracionRepository
                        .findByInstitucionIdAndNivelEducativoAndActivaTrue(
                                institucionId,
                                nivelEducativo
                        );

        for (ConfiguracionEvaluacion existente : configuraciones) {

            // No comparar la configuración consigo misma
            // cuando se está realizando una reactivación.

            if (configuracionExcluirId != null
                    && configuracionExcluirId.equals(existente.getId())) {
                continue;
            }

            LocalDate desdeExistente =
                    existente.getFechaVigenciaDesde();

            LocalDate hastaExistente =
                    existente.getFechaVigenciaHasta();

            // Si la configuración nueva no tiene fecha de finalización,
            // se considera que su vigencia continúa indefinidamente.

            boolean comienzaAntesDeQueTermineLaOtra =
                    fechaHasta == null
                    || !desdeExistente.isAfter(fechaHasta);

            // Si la configuración existente no tiene fecha de finalización,
            // se considera que continúa indefinidamente.

            boolean terminaDespuesDeQueComienceLaOtra =
                    hastaExistente == null
                    || !hastaExistente.isBefore(fechaDesde);

            if (comienzaAntesDeQueTermineLaOtra
                    && terminaDespuesDeQueComienceLaOtra) {

                throw new IllegalArgumentException(
                        "Ya existe una configuración activa para este nivel "
                        + "educativo con una vigencia que se superpone."
                );
            }
        }
    }

    // =====================================================
    // VALIDAR INSTITUCIÓN Y ORGANIZACIÓN
    // =====================================================

    private Institucion validarInstitucionActiva(
            Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "No se identificó la institución."
            );
        }

        Institucion institucion =
                institucionRepository.findById(institucionId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "La institución no existe."
                        ));

        if (!institucion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución está inactiva."
            );
        }

        if (institucion.getOrganizacion() == null
                || !institucion.getOrganizacion().isActiva()) {

            throw new IllegalArgumentException(
                    "La organización de la institución está inactiva."
            );
        }

        return institucion;
    }
}
