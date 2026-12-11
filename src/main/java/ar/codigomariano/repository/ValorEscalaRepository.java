
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.codigomariano.ejemplo1.domain.ValorEscala;

@Repository
public interface ValorEscalaRepository
        extends JpaRepository<ValorEscala, Long> {

    List<ValorEscala> findByEscalaCalificacionId(
            Long escalaCalificacionId
    );

    List<ValorEscala> findByEscalaCalificacionIdAndActivoTrue(
            Long escalaCalificacionId
    );

    List<ValorEscala>
            findByEscalaCalificacionIdOrderByOrdenVisualizacionAsc(
                    Long escalaCalificacionId
            );

    Optional<ValorEscala> findByIdAndEscalaCalificacionId(
            Long id,
            Long escalaCalificacionId
    );

    boolean existsByEscalaCalificacionIdAndCodigoIgnoreCase(
            Long escalaCalificacionId,
            String codigo
    );
}
