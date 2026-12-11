
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.codigomariano.ejemplo1.domain.EscalaCalificacion;

@Repository
public interface EscalaCalificacionRepository
        extends JpaRepository<EscalaCalificacion, Long> {

    List<EscalaCalificacion> findByConfiguracionEvaluacionId(
            Long configuracionEvaluacionId
    );

    List<EscalaCalificacion> findByConfiguracionEvaluacionIdAndActivaTrue(
            Long configuracionEvaluacionId
    );

    Optional<EscalaCalificacion> findByIdAndConfiguracionEvaluacionId(
            Long id,
            Long configuracionEvaluacionId
    );

    boolean existsByConfiguracionEvaluacionIdAndNombreIgnoreCase(
            Long configuracionEvaluacionId,
            String nombre
    );
}
