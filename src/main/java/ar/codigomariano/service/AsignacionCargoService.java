
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.AsignacionCargo;
import ar.codigomariano.ejemplo1.domain.CargoInstitucional;
import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.AsignacionCargoRepository;
import ar.codigomariano.repository.IdentidadUsuarioRepository;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.SedeRepository;

@Service
public class AsignacionCargoService {

    private final AsignacionCargoRepository cargoRepository;
    private final IdentidadUsuarioRepository identidadRepository;
    private final InstitucionRepository institucionRepository;
    private final SedeRepository sedeRepository;

    public AsignacionCargoService(
            AsignacionCargoRepository cargoRepository,
            IdentidadUsuarioRepository identidadRepository,
            InstitucionRepository institucionRepository,
            SedeRepository sedeRepository) {

        this.cargoRepository = cargoRepository;
        this.identidadRepository = identidadRepository;
        this.institucionRepository = institucionRepository;
        this.sedeRepository = sedeRepository;
    }

    @Transactional
    public AsignacionCargo asignarCargo(
            Long identidadId,
            CargoInstitucional cargo,
            Long institucionId,
            Long sedeId) {

        IdentidadUsuario identidad = identidadRepository
                .findById(identidadId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Identidad no encontrada."
                        ));

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Institución no encontrada."
                        ));

        Sede sede = null;

        if (sedeId != null) {

            sede = sedeRepository.findById(sedeId)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Sede no encontrada."
                            ));

            if (!sede.getInstitucion().getId()
                    .equals(institucion.getId())) {

                throw new IllegalArgumentException(
                        "La sede no pertenece a la institución indicada."
                );
            }
        }

        final Sede sedeFinal = sede;

        boolean duplicado = cargoRepository
                .findByIdentidadUsuarioId(identidadId)
                .stream()
                .anyMatch(asignacion ->
                        asignacion.isActivo()
                        && asignacion.getCargo() == cargo
                        && mismaInstitucion(
                                asignacion.getInstitucion(),
                                institucion)
                        && mismaSede(
                                asignacion.getSede(),
                                sedeFinal)
                );

        if (duplicado) {
            throw new IllegalArgumentException(
                    "La persona ya tiene este cargo asignado en el mismo ámbito."
            );
        }

        AsignacionCargo asignacion = new AsignacionCargo(
                cargo,
                identidad,
                institucion,
                sede
        );

        return cargoRepository.save(asignacion);
    }

    @Transactional
    public void darDeBajaCargo(Long asignacionId) {

        AsignacionCargo asignacion = cargoRepository
                .findById(asignacionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Asignación de cargo no encontrada."
                        ));

        asignacion.setActivo(false);

        cargoRepository.save(asignacion);
    }

    @Transactional(readOnly = true)
    public List<AsignacionCargo> consultarCargosPorIdentidad(
            Long identidadId) {

        if (!identidadRepository.existsById(identidadId)) {
            throw new IllegalArgumentException(
                    "Identidad no encontrada."
            );
        }

        return cargoRepository.findByIdentidadUsuarioId(identidadId);
    }

    @Transactional(readOnly = true)
    public List<AsignacionCargo> consultarCargosPorInstitucion(
            Long institucionId) {

        if (!institucionRepository.existsById(institucionId)) {
            throw new IllegalArgumentException(
                    "Institución no encontrada."
            );
        }

        return cargoRepository.findByInstitucionId(institucionId);
    }

    @Transactional(readOnly = true)
    public List<AsignacionCargo> consultarCargosPorSede(
            Long sedeId) {

        if (!sedeRepository.existsById(sedeId)) {
            throw new IllegalArgumentException(
                    "Sede no encontrada."
            );
        }

        return cargoRepository.findBySedeId(sedeId);
    }

    private boolean mismaInstitucion(
            Institucion a,
            Institucion b) {

        if (a == b) {
            return true;
        }

        if (a == null || b == null) {
            return false;
        }

        if (a.getId() == null || b.getId() == null) {
            return false;
        }

        return a.getId().equals(b.getId());
    }

    private boolean mismaSede(Sede a, Sede b) {

        if (a == b) {
            return true;
        }

        if (a == null || b == null) {
            return false;
        }

        if (a.getId() == null || b.getId() == null) {
            return false;
        }

        return a.getId().equals(b.getId());
    }
}
