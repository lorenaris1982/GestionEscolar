
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.AsignacionCargo;
import ar.codigomariano.ejemplo1.domain.CargoInstitucional;

public interface AsignacionCargoRepository
        extends JpaRepository<AsignacionCargo, Long> {

    List<AsignacionCargo> findByIdentidadUsuarioId(
            Long identidadUsuarioId);

    List<AsignacionCargo> findByInstitucionId(
            Long institucionId);

    List<AsignacionCargo> findBySedeId(
            Long sedeId);

    List<AsignacionCargo> findByCargoAndActivoTrue(
            CargoInstitucional cargo);

    boolean existsByIdentidadUsuarioIdAndCargoAndInstitucionIdAndSedeIdAndActivoTrue(
            Long identidadUsuarioId,
            CargoInstitucional cargo,
            Long institucionId,
            Long sedeId);
}
