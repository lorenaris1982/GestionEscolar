
package ar.codigomariano.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.EstadoPlanEstudio;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.PlanEstudio;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.OfertaEducativaRepository;
import ar.codigomariano.repository.PlanEstudioRepository;

@Service
public class PlanEstudioService {

    private final PlanEstudioRepository planRepository;
    private final OfertaEducativaRepository ofertaRepository;
    private final InstitucionRepository institucionRepository;

    public PlanEstudioService(
            PlanEstudioRepository planRepository,
            OfertaEducativaRepository ofertaRepository,
            InstitucionRepository institucionRepository) {

        this.planRepository = planRepository;
        this.ofertaRepository = ofertaRepository;
        this.institucionRepository = institucionRepository;
    }

    // =====================================================
    // LISTAR PLANES DE LA INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<PlanEstudio> listarPorInstitucion(
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        return planRepository.findAll()
                .stream()
                .filter(plan -> plan.getOfertaEducativa() != null)
                .filter(plan -> plan.getOfertaEducativa()
                        .getInstitucion() != null)
                .filter(plan -> institucionId.equals(
                        plan.getOfertaEducativa()
                                .getInstitucion().getId()))
                .toList();
    }

    // =====================================================
    // LISTAR PLANES DE UNA OFERTA EDUCATIVA
    // =====================================================

    @Transactional(readOnly = true)
    public List<PlanEstudio> listarPorOferta(
            Long ofertaEducativaId,
            Long institucionId) {

        obtenerOfertaDeInstitucion(
                ofertaEducativaId,
                institucionId);

        return planRepository.findByOfertaEducativaId(
                ofertaEducativaId);
    }

    // =====================================================
    // OBTENER UN PLAN
    // =====================================================

    @Transactional(readOnly = true)
    public PlanEstudio obtenerPlan(
            Long planId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        return planRepository
                .findByIdAndOfertaEducativaInstitucionId(
                        planId,
                        institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El plan no existe o no pertenece a tu institución."));
    }

    // =====================================================
    // REGISTRAR PLAN DE ESTUDIO
    // =====================================================

    @Transactional
    public PlanEstudio registrarPlan(
            String nombre,
            String codigo,
            Integer version,
            LocalDate fechaVigenciaDesde,
            LocalDate fechaVigenciaHasta,
            String descripcion,
            Long ofertaEducativaId,
            Long institucionId) {

        validarDatos(nombre, version);
        validarFechas(fechaVigenciaDesde, fechaVigenciaHasta);

        Institucion institucion =
                obtenerInstitucionActiva(institucionId);

        OfertaEducativa oferta =
                obtenerOfertaDeInstitucion(
                        ofertaEducativaId,
                        institucionId);

        if (!oferta.isActiva()) {
            throw new IllegalArgumentException(
                    "La oferta educativa se encuentra inactiva.");
        }

        String codigoNormalizado =
                normalizarCodigo(codigo);

        validarCodigoDisponible(
                ofertaEducativaId,
                codigoNormalizado,
                version);

        PlanEstudio plan = new PlanEstudio(
                nombre.trim(),
                codigoNormalizado,
                version,
                oferta,
                null
        );

        plan.setFechaVigenciaDesde(fechaVigenciaDesde);
        plan.setFechaVigenciaHasta(fechaVigenciaHasta);
        plan.setDescripcion(descripcion);
        plan.setEstado(EstadoPlanEstudio.BORRADOR);

        return planRepository.save(plan);
    }

    // =====================================================
    // CAMBIAR ESTADO DEL PLAN
    // =====================================================

    @Transactional
    public void cambiarEstado(
            Long planId,
            EstadoPlanEstudio nuevoEstado,
            Long institucionId) {

        if (nuevoEstado == null) {
            throw new IllegalArgumentException(
                    "El nuevo estado es obligatorio.");
        }

        obtenerInstitucionActiva(institucionId);

        PlanEstudio plan = obtenerPlan(
                planId,
                institucionId);

        if (plan.getEstado() == nuevoEstado) {
            throw new IllegalArgumentException(
                    "El plan ya se encuentra en ese estado.");
        }

        if (nuevoEstado == EstadoPlanEstudio.VIGENTE) {

            if (plan.getOfertaEducativa() == null
                    || !plan.getOfertaEducativa().isActiva()) {

                throw new IllegalArgumentException(
                        "No se puede poner vigente un plan de una oferta inactiva.");
            }

            if (plan.getFechaVigenciaDesde() != null
                    && plan.getFechaVigenciaDesde()
                            .isAfter(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "El plan todavía no alcanzó su fecha de vigencia.");
            }

            if (plan.getFechaVigenciaHasta() != null
                    && plan.getFechaVigenciaHasta()
                            .isBefore(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "La vigencia del plan ya finalizó.");
            }
        }

        plan.setEstado(nuevoEstado);

        planRepository.save(plan);
    }

    // =====================================================
    // VALIDAR DATOS
    // =====================================================

    private void validarDatos(
            String nombre,
            Integer version) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del plan de estudios es obligatorio.");
        }

        if (nombre.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 150 caracteres.");
        }

        if (version == null || version < 1) {
            throw new IllegalArgumentException(
                    "La versión debe ser un número mayor que cero.");
        }
    }

    // =====================================================
    // VALIDAR FECHAS
    // =====================================================

    private void validarFechas(
            LocalDate fechaDesde,
            LocalDate fechaHasta) {

        if (fechaDesde != null
                && fechaHasta != null
                && fechaHasta.isBefore(fechaDesde)) {

            throw new IllegalArgumentException(
                    "La fecha de finalización no puede ser anterior al inicio.");
        }
    }

    // =====================================================
    // NORMALIZAR CÓDIGO
    // =====================================================

    private String normalizarCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        String resultado = codigo.trim();

        if (resultado.length() > 50) {
            throw new IllegalArgumentException(
                    "El código no puede superar los 50 caracteres.");
        }

        return resultado;
    }

    // =====================================================
    // VALIDAR CÓDIGO Y VERSIÓN
    // =====================================================

    private void validarCodigoDisponible(
            Long ofertaEducativaId,
            String codigo,
            Integer version) {

        if (codigo == null) {
            return;
        }

        boolean existe = planRepository
                .existsByOfertaEducativaIdAndCarreraIsNullAndCodigoAndVersion(
                        ofertaEducativaId,
                        codigo,
                        version);

        if (existe) {
            throw new IllegalArgumentException(
                    "Ya existe un plan con ese código y versión en la oferta educativa.");
        }
    }

    // =====================================================
    // OBTENER INSTITUCIÓN ACTIVA
    // =====================================================

    private Institucion obtenerInstitucionActiva(
            Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "La institución es obligatoria.");
        }

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La institución no existe."));

        if (!institucion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución se encuentra inactiva.");
        }

        if (institucion.getOrganizacion() == null
                || !institucion.getOrganizacion().isActiva()) {

            throw new IllegalArgumentException(
                    "La organización de la institución está inactiva.");
        }

        return institucion;
    }

    // =====================================================
    // OBTENER OFERTA DE LA INSTITUCIÓN
    // =====================================================

    private OfertaEducativa obtenerOfertaDeInstitucion(
            Long ofertaEducativaId,
            Long institucionId) {

        if (ofertaEducativaId == null) {
            throw new IllegalArgumentException(
                    "La oferta educativa es obligatoria.");
        }

        obtenerInstitucionActiva(institucionId);

        OfertaEducativa oferta = ofertaRepository
                .findById(ofertaEducativaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La oferta educativa no existe."));

        if (oferta.getInstitucion() == null
                || !oferta.getInstitucion().getId()
                        .equals(institucionId)) {

            throw new IllegalArgumentException(
                    "La oferta educativa no pertenece a tu institución.");
        }

        if (oferta.getSede() != null
                && (!oferta.getSede().isActiva()
                || oferta.getSede().getInstitucion() == null
                || !oferta.getSede().getInstitucion().getId()
                        .equals(institucionId))) {

            throw new IllegalArgumentException(
                    "La sede de la oferta educativa no está disponible.");
        }

        return oferta;
    }
}
