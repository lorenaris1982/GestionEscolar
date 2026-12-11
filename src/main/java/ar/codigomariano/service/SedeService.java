
package ar.codigomariano.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Localidad;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.LocalidadRepository;
import ar.codigomariano.repository.SedeRepository;

@Service
public class SedeService {

    private final SedeRepository sedeRepository;
    private final InstitucionRepository institucionRepository;
    private final LocalidadRepository localidadRepository;

    public SedeService(
            SedeRepository sedeRepository,
            InstitucionRepository institucionRepository,
            LocalidadRepository localidadRepository) {

        this.sedeRepository = sedeRepository;
        this.institucionRepository = institucionRepository;
        this.localidadRepository = localidadRepository;
    }

    @Transactional
    public Sede registrarSede(
            String nombre,
            Long institucionId,
            Long localidadId,
            String direccion,
            String telefono,
            String email,
            Long organizacionId) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la sede es obligatorio.");
        }

        if (institucionId == null || localidadId == null
                || organizacionId == null) {
            throw new IllegalArgumentException(
                    "La institución, localidad y organización son obligatorias.");
        }

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La institución seleccionada no existe."));

        validarInstitucion(institucion, organizacionId);

        Localidad localidad = localidadRepository
                .findById(localidadId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La localidad seleccionada no existe."));

        if (!localidad.isActiva()) {
            throw new IllegalArgumentException(
                    "La localidad seleccionada está inactiva.");
        }

        if (localidad.getProvincia() == null
                || !localidad.getProvincia().isActiva()) {
            throw new IllegalArgumentException(
                    "La provincia de la localidad está inactiva.");
        }

        Sede sede = new Sede(
                nombre.trim(),
                institucion,
                localidad,
                direccion
        );

        sede.setTelefono(telefono);
        sede.setEmail(email);
        sede.setActiva(true);

        return sedeRepository.save(sede);
    }

    @Transactional
    public void desactivarSede(Long sedeId, Long organizacionId) {

        Sede sede = obtenerSedeDeOrganizacion(
                sedeId, organizacionId);

        if (!sede.isActiva()) {
            throw new IllegalArgumentException(
                    "La sede ya se encuentra inactiva.");
        }

        sede.setActiva(false);
        sedeRepository.save(sede);
    }

    @Transactional
    public void reactivarSede(Long sedeId, Long organizacionId) {

        Sede sede = obtenerSedeDeOrganizacion(
                sedeId, organizacionId);

        if (sede.isActiva()) {
            throw new IllegalArgumentException(
                    "La sede ya se encuentra activa.");
        }

        validarInstitucion(
                sede.getInstitucion(), organizacionId);

        if (sede.getLocalidad() == null
                || !sede.getLocalidad().isActiva()
                || sede.getLocalidad().getProvincia() == null
                || !sede.getLocalidad().getProvincia().isActiva()) {

            throw new IllegalArgumentException(
                    "No se puede reactivar la sede porque su localidad "
                    + "o provincia está inactiva.");
        }

        sede.setActiva(true);
        sedeRepository.save(sede);
    }

    private Sede obtenerSedeDeOrganizacion(
            Long sedeId, Long organizacionId) {

        if (sedeId == null || organizacionId == null) {
            throw new IllegalArgumentException(
                    "La sede y la organización son obligatorias.");
        }

        Sede sede = sedeRepository.findById(sedeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La sede seleccionada no existe."));

        if (sede.getInstitucion() == null
                || sede.getInstitucion().getOrganizacion() == null
                || !sede.getInstitucion().getOrganizacion().getId()
                        .equals(organizacionId)) {

            throw new IllegalArgumentException(
                    "La sede no pertenece a tu organización.");
        }

        return sede;
    }

    private void validarInstitucion(
            Institucion institucion, Long organizacionId) {

        if (!institucion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución se encuentra inactiva.");
        }

        if (institucion.getOrganizacion() == null
                || !institucion.getOrganizacion().getId()
                        .equals(organizacionId)) {

            throw new IllegalArgumentException(
                    "La institución no pertenece a tu organización.");
        }

        if (!institucion.getOrganizacion().isActiva()) {
            throw new IllegalArgumentException(
                    "La organización se encuentra inactiva.");
        }
    }
}
