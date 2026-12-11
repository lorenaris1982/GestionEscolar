
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.EstadoPlanEstudio;
import ar.codigomariano.ejemplo1.domain.Materia;
import ar.codigomariano.ejemplo1.domain.MateriaPlanEstudio;
import ar.codigomariano.ejemplo1.domain.PlanEstudio;
import ar.codigomariano.repository.MateriaPlanEstudioRepository;

@Service
public class MateriaPlanEstudioService {

    private final MateriaPlanEstudioRepository asociacionRepository;
    private final PlanEstudioService planEstudioService;
    private final MateriaService materiaService;

    public MateriaPlanEstudioService(
            MateriaPlanEstudioRepository asociacionRepository,
            PlanEstudioService planEstudioService,
            MateriaService materiaService) {

        this.asociacionRepository = asociacionRepository;
        this.planEstudioService = planEstudioService;
        this.materiaService = materiaService;
    }

    // =====================================================
    // LISTAR MATERIAS DE UN PLAN
    // =====================================================

    @Transactional(readOnly = true)
    public List<MateriaPlanEstudio> listarPorPlan(
            Long planId,
            Long institucionId) {

        planEstudioService.obtenerPlan(planId, institucionId);

        return asociacionRepository.findByPlanEstudioId(planId);
    }

    // =====================================================
    // AGREGAR MATERIA A UN PLAN
    // =====================================================

    @Transactional
    public MateriaPlanEstudio agregarMateria(
            Long planId,
            Long materiaId,
            String ubicacionCurricular,
            Integer cargaHorariaSemanal,
            boolean obligatoria,
            Long institucionId) {

        PlanEstudio plan = obtenerPlanEditable(
                planId, institucionId);

        Materia materia = materiaService.obtenerMateria(
                materiaId, institucionId);

        validarMateriaActiva(materia);

        validarDatos(
                ubicacionCurricular,
                cargaHorariaSemanal);

        // Buscar si ya existe una asociación,
        // incluso si anteriormente fue desactivada.

        MateriaPlanEstudio existente =
                asociacionRepository
                        .findByPlanEstudioIdAndMateriaId(
                                planId,
                                materiaId)
                        .orElse(null);

        if (existente != null) {

            if (existente.isActiva()) {
                throw new IllegalArgumentException(
                        "La materia ya está asociada a este plan.");
            }

            existente.setUbicacionCurricular(
                    ubicacionCurricular);

            existente.setCargaHorariaSemanal(
                    cargaHorariaSemanal);

            existente.setObligatoria(obligatoria);
            existente.setActiva(true);

            return asociacionRepository.save(existente);
        }

        MateriaPlanEstudio asociacion =
                new MateriaPlanEstudio(
                        plan,
                        materia,
                        ubicacionCurricular,
                        cargaHorariaSemanal,
                        obligatoria);

        asociacion.setActiva(true);

        return asociacionRepository.save(asociacion);
    }

    // =====================================================
    // EDITAR ASOCIACIÓN
    // =====================================================

    @Transactional
    public MateriaPlanEstudio editarAsociacion(
            Long asociacionId,
            String ubicacionCurricular,
            Integer cargaHorariaSemanal,
            boolean obligatoria,
            Long institucionId) {

        MateriaPlanEstudio asociacion =
                obtenerAsociacionDeInstitucion(
                        asociacionId,
                        institucionId);

        obtenerPlanEditable(
                asociacion.getPlanEstudio().getId(),
                institucionId);

        if (!asociacion.isActiva()) {
            throw new IllegalArgumentException(
                    "No se puede editar una asociación inactiva.");
        }

        validarMateriaActiva(asociacion.getMateria());

        validarDatos(
                ubicacionCurricular,
                cargaHorariaSemanal);

        asociacion.setUbicacionCurricular(
                ubicacionCurricular);

        asociacion.setCargaHorariaSemanal(
                cargaHorariaSemanal);

        asociacion.setObligatoria(obligatoria);

        return asociacionRepository.save(asociacion);
    }

    // =====================================================
    // DESACTIVAR ASOCIACIÓN
    // =====================================================

    @Transactional
    public void desactivarAsociacion(
            Long asociacionId,
            Long institucionId) {

        MateriaPlanEstudio asociacion =
                obtenerAsociacionDeInstitucion(
                        asociacionId,
                        institucionId);

        obtenerPlanEditable(
                asociacion.getPlanEstudio().getId(),
                institucionId);

        if (!asociacion.isActiva()) {
            throw new IllegalArgumentException(
                    "La asociación ya está inactiva.");
        }

        asociacion.setActiva(false);

        asociacionRepository.save(asociacion);
    }

    // =====================================================
    // REACTIVAR ASOCIACIÓN
    // =====================================================

    @Transactional
    public void reactivarAsociacion(
            Long asociacionId,
            Long institucionId) {

        MateriaPlanEstudio asociacion =
                obtenerAsociacionDeInstitucion(
                        asociacionId,
                        institucionId);

        obtenerPlanEditable(
                asociacion.getPlanEstudio().getId(),
                institucionId);

        if (asociacion.isActiva()) {
            throw new IllegalArgumentException(
                    "La asociación ya está activa.");
        }

        validarMateriaActiva(asociacion.getMateria());

        asociacion.setActiva(true);

        asociacionRepository.save(asociacion);
    }

    // =====================================================
    // OBTENER PLAN EDITABLE
    // =====================================================

    private PlanEstudio obtenerPlanEditable(
            Long planId,
            Long institucionId) {

        PlanEstudio plan =
                planEstudioService.obtenerPlan(
                        planId,
                        institucionId);

        if (plan.getEstado() != EstadoPlanEstudio.BORRADOR) {
            throw new IllegalArgumentException(
                    "Solo se pueden modificar las materias "
                    + "de un plan en estado BORRADOR.");
        }

        return plan;
    }

    // =====================================================
    // OBTENER ASOCIACIÓN DE LA INSTITUCIÓN
    // =====================================================

    private MateriaPlanEstudio obtenerAsociacionDeInstitucion(
            Long asociacionId,
            Long institucionId) {

        if (asociacionId == null || institucionId == null) {
            throw new IllegalArgumentException(
                    "La asociación y la institución son obligatorias.");
        }

        return asociacionRepository
                .findByIdAndPlanEstudioOfertaEducativaInstitucionId(
                        asociacionId,
                        institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La asociación no existe o no pertenece "
                        + "a tu institución."));
    }

    // =====================================================
    // VALIDAR MATERIA ACTIVA
    // =====================================================

    private void validarMateriaActiva(Materia materia) {

        if (materia == null || !materia.isActiva()) {
            throw new IllegalArgumentException(
                    "La materia no existe o se encuentra inactiva.");
        }
    }

    // =====================================================
    // VALIDAR DATOS DE LA ASOCIACIÓN
    // =====================================================

    private void validarDatos(
            String ubicacionCurricular,
            Integer cargaHorariaSemanal) {

        if (ubicacionCurricular != null
                && ubicacionCurricular.trim().length() > 100) {

            throw new IllegalArgumentException(
                    "La ubicación curricular no puede superar "
                    + "los 100 caracteres.");
        }

        if (cargaHorariaSemanal != null
                && cargaHorariaSemanal < 1) {

            throw new IllegalArgumentException(
                    "La carga horaria semanal debe ser mayor que cero.");
        }
    }
}
