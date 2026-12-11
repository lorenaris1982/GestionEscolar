
package ar.codigomariano.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.EstadoPeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.PeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.TipoPeriodoLectivo;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.OfertaEducativaRepository;
import ar.codigomariano.repository.PeriodoLectivoRepository;

@Service
public class PeriodoLectivoService {

    private final PeriodoLectivoRepository periodoRepository;
    private final OfertaEducativaRepository ofertaRepository;
    private final InstitucionRepository institucionRepository;

    public PeriodoLectivoService(
            PeriodoLectivoRepository periodoRepository,
            OfertaEducativaRepository ofertaRepository,
            InstitucionRepository institucionRepository) {

        this.periodoRepository = periodoRepository;
        this.ofertaRepository = ofertaRepository;
        this.institucionRepository = institucionRepository;
    }

    // =====================================================
    // LISTAR PERÍODOS DE UNA OFERTA
    // =====================================================

    @Transactional(readOnly = true)
    public List<PeriodoLectivo> listarPorOferta(
            Long ofertaEducativaId,
            Long institucionId) {

        obtenerOfertaDeInstitucion(
                ofertaEducativaId,
                institucionId);

        return periodoRepository.findByOfertaEducativaId(
                ofertaEducativaId);
    }

    // =====================================================
    // LISTAR PERÍODOS DE LA INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<PeriodoLectivo> listarPorInstitucion(
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        return periodoRepository.findAll()
                .stream()
                .filter(periodo ->
                        periodo.getOfertaEducativa() != null
                        && periodo.getOfertaEducativa().getInstitucion() != null
                        && institucionId.equals(
                                periodo.getOfertaEducativa()
                                        .getInstitucion().getId()))
                .toList();
    }

    // =====================================================
    // OBTENER PERÍODO
    // =====================================================

    @Transactional(readOnly = true)
    public PeriodoLectivo obtenerPeriodo(
            Long periodoId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        if (periodoId == null) {
            throw new IllegalArgumentException(
                    "El período lectivo es obligatorio.");
        }

        PeriodoLectivo periodo = periodoRepository.findById(periodoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El período lectivo no existe."));

        if (periodo.getOfertaEducativa() == null
                || periodo.getOfertaEducativa().getInstitucion() == null
                || !institucionId.equals(
                        periodo.getOfertaEducativa()
                                .getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "El período lectivo no pertenece a tu institución.");
        }

        return periodo;
    }

    // =====================================================
    // REGISTRAR PERÍODO LECTIVO
    // =====================================================

    @Transactional
    public PeriodoLectivo registrarPeriodo(
            String nombre,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            TipoPeriodoLectivo tipoPeriodo,
            Long ofertaEducativaId,
            Long institucionId) {

        validarDatos(
                nombre,
                fechaInicio,
                fechaFin,
                tipoPeriodo);

        OfertaEducativa oferta =
                obtenerOfertaDeInstitucion(
                        ofertaEducativaId,
                        institucionId);

        if (!oferta.isActiva()) {
            throw new IllegalArgumentException(
                    "La oferta educativa se encuentra inactiva.");
        }

        boolean existe = periodoRepository
                .existsByOfertaEducativaIdAndNombreIgnoreCase(
                        ofertaEducativaId,
                        nombre.trim());

        if (existe) {
            throw new IllegalArgumentException(
                    "Ya existe un período con ese nombre en la oferta educativa.");
        }

        PeriodoLectivo periodo = new PeriodoLectivo(
                nombre.trim(),
                fechaInicio,
                fechaFin,
                tipoPeriodo,
                oferta);

        periodo.setEstado(EstadoPeriodoLectivo.PLANIFICADO);

        return periodoRepository.save(periodo);
    }

    // =====================================================
    // CAMBIAR ESTADO
    // =====================================================

    @Transactional
    public void cambiarEstado(
            Long periodoId,
            EstadoPeriodoLectivo nuevoEstado,
            Long institucionId) {

        if (nuevoEstado == null) {
            throw new IllegalArgumentException(
                    "El nuevo estado es obligatorio.");
        }

        PeriodoLectivo periodo =
                obtenerPeriodo(periodoId, institucionId);

        if (periodo.getEstado() == nuevoEstado) {
            throw new IllegalArgumentException(
                    "El período ya se encuentra en ese estado.");
        }

        if (nuevoEstado == EstadoPeriodoLectivo.EN_CURSO) {

            if (!periodo.getOfertaEducativa().isActiva()) {
                throw new IllegalArgumentException(
                        "No se puede iniciar un período de una oferta inactiva.");
            }

            LocalDate hoy = LocalDate.now();

            if (hoy.isBefore(periodo.getFechaInicio())
                    || hoy.isAfter(periodo.getFechaFin())) {

                throw new IllegalArgumentException(
                        "El período no está dentro de sus fechas de vigencia.");
            }
        }

        periodo.setEstado(nuevoEstado);

        periodoRepository.save(periodo);
    }

    // =====================================================
    // VALIDAR DATOS
    // =====================================================

    private void validarDatos(
            String nombre,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            TipoPeriodoLectivo tipoPeriodo) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del período es obligatorio.");
        }

        if (nombre.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 100 caracteres.");
        }

        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException(
                    "Las fechas de inicio y finalización son obligatorias.");
        }

        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException(
                    "La fecha de finalización no puede ser anterior al inicio.");
        }

        if (tipoPeriodo == null) {
            throw new IllegalArgumentException(
                    "El tipo de período lectivo es obligatorio.");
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

        obtenerInstitucionActiva(institucionId);

        if (ofertaEducativaId == null) {
            throw new IllegalArgumentException(
                    "La oferta educativa es obligatoria.");
        }

        OfertaEducativa oferta = ofertaRepository
                .findById(ofertaEducativaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La oferta educativa no existe."));

        if (oferta.getInstitucion() == null
                || !institucionId.equals(
                        oferta.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La oferta educativa no pertenece a tu institución.");
        }

        if (oferta.getSede() != null
                && (!oferta.getSede().isActiva()
                || oferta.getSede().getInstitucion() == null
                || !institucionId.equals(
                        oferta.getSede().getInstitucion().getId()))) {

            throw new IllegalArgumentException(
                    "La sede de la oferta educativa no está disponible.");
        }

        return oferta;
    }
}
