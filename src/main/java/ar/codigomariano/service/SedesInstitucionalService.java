
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Localidad;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.LocalidadRepository;
import ar.codigomariano.repository.SedeRepository;

@Service
public class SedesInstitucionalService {

    private final SedeRepository sedeRepository;
    private final InstitucionRepository institucionRepository;
    private final LocalidadRepository localidadRepository;

    public SedesInstitucionalService(
            SedeRepository sedeRepository,
            InstitucionRepository institucionRepository,
            LocalidadRepository localidadRepository) {

        this.sedeRepository = sedeRepository;
        this.institucionRepository = institucionRepository;
        this.localidadRepository = localidadRepository;
    }

    // =====================================================
    // LISTAR SEDES DE LA INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<Sede> listarSedes(Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        return sedeRepository.findByInstitucionId(institucionId);
    }

    // =====================================================
    // OBTENER UNA SEDE PARA CONSULTAR O EDITAR
    // =====================================================

    @Transactional(readOnly = true)
    public Sede obtenerSede(
            Long sedeId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        return buscarSedeDeInstitucion(sedeId, institucionId);
    }

    // =====================================================
    // REGISTRAR UNA NUEVA SEDE
    // =====================================================

    @Transactional
    public Sede registrarSede(
            String nombre,
            Long localidadId,
            String direccion,
            String telefono,
            String email,
            Long institucionId) {

        validarDatos(nombre, direccion);

        Institucion institucion =
                obtenerInstitucionActiva(institucionId);

        Localidad localidad =
                obtenerLocalidadActiva(localidadId);

        Sede sede = new Sede(
                nombre.trim(),
                institucion,
                localidad,
                direccion.trim()
        );

        sede.setTelefono(normalizarOpcional(telefono));
        sede.setEmail(normalizarOpcional(email));
        sede.setActiva(true);

        return sedeRepository.save(sede);
    }

    // =====================================================
    // EDITAR UNA SEDE
    // =====================================================

    @Transactional
    public Sede editarSede(
            Long sedeId,
            String nombre,
            Long localidadId,
            String direccion,
            String telefono,
            String email,
            Long institucionId) {

        validarDatos(nombre, direccion);

        obtenerInstitucionActiva(institucionId);

        Sede sede = buscarSedeDeInstitucion(
                sedeId, institucionId);

        Localidad localidad =
                obtenerLocalidadActiva(localidadId);

        sede.setNombre(nombre.trim());
        sede.setLocalidad(localidad);
        sede.setDireccion(direccion.trim());
        sede.setTelefono(normalizarOpcional(telefono));
        sede.setEmail(normalizarOpcional(email));

        return sedeRepository.save(sede);
    }

    // =====================================================
    // DESACTIVAR UNA SEDE
    // =====================================================

    @Transactional
    public void desactivarSede(
            Long sedeId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        Sede sede = buscarSedeDeInstitucion(
                sedeId, institucionId);

        if (!sede.isActiva()) {
            throw new IllegalArgumentException(
                    "La sede ya se encuentra inactiva.");
        }

        sede.setActiva(false);

        sedeRepository.save(sede);
    }

    // =====================================================
    // REACTIVAR UNA SEDE
    // =====================================================

    @Transactional
    public void reactivarSede(
            Long sedeId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        Sede sede = buscarSedeDeInstitucion(
                sedeId, institucionId);

        if (sede.isActiva()) {
            throw new IllegalArgumentException(
                    "La sede ya se encuentra activa.");
        }

        obtenerLocalidadActiva(sede.getLocalidad().getId());

        sede.setActiva(true);

        sedeRepository.save(sede);
    }

    // =====================================================
    // VALIDAR DATOS
    // =====================================================

    private void validarDatos(
            String nombre,
            String direccion) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la sede es obligatorio.");
        }

        if (nombre.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 150 caracteres.");
        }

        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException(
                    "La dirección de la sede es obligatoria.");
        }

        if (direccion.trim().length() > 200) {
            throw new IllegalArgumentException(
                    "La dirección no puede superar los 200 caracteres.");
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
    // OBTENER LOCALIDAD ACTIVA
    // =====================================================

    private Localidad obtenerLocalidadActiva(
            Long localidadId) {

        if (localidadId == null) {
            throw new IllegalArgumentException(
                    "La localidad es obligatoria.");
        }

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

        return localidad;
    }

    // =====================================================
    // VERIFICAR PERTENENCIA DE LA SEDE
    // =====================================================

    private Sede buscarSedeDeInstitucion(
            Long sedeId,
            Long institucionId) {

        if (sedeId == null || institucionId == null) {
            throw new IllegalArgumentException(
                    "La sede y la institución son obligatorias.");
        }

        Sede sede = sedeRepository.findById(sedeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La sede seleccionada no existe."));

        if (sede.getInstitucion() == null
                || !sede.getInstitucion().getId()
                        .equals(institucionId)) {

            throw new IllegalArgumentException(
                    "La sede no pertenece a tu institución.");
        }

        return sede;
    }

    // =====================================================
    // NORMALIZAR CAMPOS OPCIONALES
    // =====================================================

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
}

