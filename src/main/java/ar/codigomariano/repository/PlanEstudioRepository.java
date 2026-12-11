
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.EstadoPlanEstudio;
import ar.codigomariano.ejemplo1.domain.PlanEstudio;

public interface PlanEstudioRepository
        extends JpaRepository<PlanEstudio, Long> {

    List<PlanEstudio> findByOfertaEducativaId(
            Long ofertaEducativaId
    );

    List<PlanEstudio> findByOfertaEducativaIdAndEstado(
            Long ofertaEducativaId,
            EstadoPlanEstudio estado
    );

    List<PlanEstudio> findByCarreraId(
            Long carreraId
    );

    List<PlanEstudio> findByCarreraIdAndEstado(
            Long carreraId,
            EstadoPlanEstudio estado
    );

    Optional<PlanEstudio> findByIdAndOfertaEducativaInstitucionId(
            Long id,
            Long institucionId
    );

    boolean existsByOfertaEducativaIdAndCarreraIsNullAndCodigoAndVersion(
            Long ofertaEducativaId,
            String codigo,
            Integer version
    );

    boolean existsByCarreraIdAndCodigoAndVersion(
            Long carreraId,
            String codigo,
            Integer version
    );
}
