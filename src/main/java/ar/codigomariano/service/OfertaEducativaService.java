
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.ejemplo1.domain.NivelEducativo;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.OfertaEducativaRepository;
import ar.codigomariano.repository.SedeRepository;

@Service
public class OfertaEducativaService {

    private final OfertaEducativaRepository ofertaRepository;
    private final InstitucionRepository institucionRepository;
    private final SedeRepository sedeRepository;

    public OfertaEducativaService(
            OfertaEducativaRepository ofertaRepository,
            InstitucionRepository institucionRepository,
            SedeRepository sedeRepository) {

        this.ofertaRepository = ofertaRepository;
        this.institucionRepository = institucionRepository;
        this.sedeRepository = sedeRepository;
    }

    @Transactional(readOnly = true)
    public List<OfertaEducativa> listarPorInstitucion(Long institucionId) {

        validarInstitucionActiva(institucionId);

        return ofertaRepository.findByInstitucionId(institucionId);
    }

    @Transactional(readOnly = true)
    public List<OfertaEducativa> listarActivasPorInstitucion(
            Long institucionId) {

        validarInstitucionActiva(institucionId);

        return ofertaRepository.findByInstitucionIdAndActivaTrue(
                institucionId);
    }

    @Transactional(readOnly = true)
    public List<OfertaEducativa> listarPorSede(
            Long sedeId,
            Long institucionId) {

        validarInstitucionActiva(institucionId);

        Sede sede = obtenerSedeDeInstitucion(sedeId, institucionId);

        if (!sede.isActiva()) {
            throw new IllegalArgumentException(
                    "La sede se encuentra inactiva.");
        }

        return ofertaRepository.findBySedeId(sedeId);
    }

    @Transactional(readOnly = true)
    public OfertaEducativa obtenerPorId(
            Long ofertaId,
            Long institucionId) {

        validarInstitucionActiva(institucionId);

        OfertaEducativa oferta = ofertaRepository.findById(ofertaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la oferta educativa."));

        validarPertenenciaInstitucional(oferta, institucionId);

        return oferta;
    }

    @Transactional
    public OfertaEducativa registrar(
            NivelEducativo nivelEducativo,
            Long institucionId,
            Long sedeId) {

        Institucion institucion =
                validarInstitucionActiva(institucionId);

        if (nivelEducativo == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un nivel educativo.");
        }

        Sede sede = null;

        if (sedeId != null) {
            sede = obtenerSedeDeInstitucion(sedeId, institucionId);

            if (!sede.isActiva()) {
                throw new IllegalArgumentException(
                        "No se puede asociar una oferta a una sede inactiva.");
            }
        }

        validarOfertaDuplicada(
                institucionId,
                sedeId,
                nivelEducativo);

        OfertaEducativa oferta = new OfertaEducativa(
                nivelEducativo,
                institucion,
                sede);

        return ofertaRepository.save(oferta);
    }

    @Transactional
    public void desactivar(
            Long ofertaId,
            Long institucionId) {

        OfertaEducativa oferta = obtenerPorId(ofertaId, institucionId);

        if (!oferta.isActiva()) {
            throw new IllegalArgumentException(
                    "La oferta educativa ya se encuentra inactiva.");
        }

        oferta.setActiva(false);

        ofertaRepository.save(oferta);
    }

    @Transactional
    public void reactivar(
            Long ofertaId,
            Long institucionId) {

        OfertaEducativa oferta = obtenerPorId(ofertaId, institucionId);

        if (oferta.isActiva()) {
            throw new IllegalArgumentException(
                    "La oferta educativa ya se encuentra activa.");
        }

        if (oferta.getSede() != null) {
            Sede sede = obtenerSedeDeInstitucion(
                    oferta.getSede().getId(),
                    institucionId);

            if (!sede.isActiva()) {
                throw new IllegalArgumentException(
                        "No se puede reactivar la oferta porque su sede está inactiva.");
            }
        }

        validarOfertaDuplicada(
                institucionId,
                oferta.getSede() != null
                        ? oferta.getSede().getId()
                        : null,
                oferta.getNivelEducativo());

        oferta.setActiva(true);

        ofertaRepository.save(oferta);
    }

    private Institucion validarInstitucionActiva(Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "La institución es obligatoria.");
        }

        Institucion institucion = institucionRepository.findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la institución."));

        if (!institucion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución se encuentra inactiva.");
        }

        if (institucion.getOrganizacion() == null
                || !institucion.getOrganizacion().isActiva()) {

            throw new IllegalArgumentException(
                    "La organización de la institución se encuentra inactiva.");
        }

        return institucion;
    }

    private Sede obtenerSedeDeInstitucion(
            Long sedeId,
            Long institucionId) {

        if (sedeId == null) {
            throw new IllegalArgumentException(
                    "La sede es obligatoria.");
        }

        Sede sede = sedeRepository.findById(sedeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la sede."));

        if (sede.getInstitucion() == null
                || !institucionId.equals(sede.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La sede no pertenece a la institución indicada.");
        }

        return sede;
    }

    private void validarPertenenciaInstitucional(
            OfertaEducativa oferta,
            Long institucionId) {

        if (oferta.getInstitucion() == null
                || !institucionId.equals(
                        oferta.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La oferta educativa no pertenece a esta institución.");
        }
    }

    private void validarOfertaDuplicada(
            Long institucionId,
            Long sedeId,
            NivelEducativo nivelEducativo) {

        boolean existe;

        if (sedeId == null) {
            existe = ofertaRepository
                    .existsByInstitucionIdAndNivelEducativoAndSedeIsNullAndActivaTrue(
                            institucionId,
                            nivelEducativo);
        } else {
            existe = ofertaRepository
                    .existsByInstitucionIdAndSedeIdAndNivelEducativoAndActivaTrue(
                            institucionId,
                            sedeId,
                            nivelEducativo);
        }

        if (existe) {
            throw new IllegalArgumentException(
                    "Ya existe una oferta activa para ese nivel educativo en el ámbito seleccionado.");
        }
    }
}
