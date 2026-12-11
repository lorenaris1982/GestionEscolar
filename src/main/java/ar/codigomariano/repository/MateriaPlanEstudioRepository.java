
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.MateriaPlanEstudio;

public interface MateriaPlanEstudioRepository
        extends JpaRepository<MateriaPlanEstudio, Long> {

    List<MateriaPlanEstudio> findByPlanEstudioId(
            Long planEstudioId
    );

    List<MateriaPlanEstudio> findByPlanEstudioIdAndActivaTrue(
            Long planEstudioId
    );

    List<MateriaPlanEstudio> findByMateriaId(
            Long materiaId
    );

    List<MateriaPlanEstudio> findByMateriaIdAndActivaTrue(
            Long materiaId
    );

    Optional<MateriaPlanEstudio> findByIdAndPlanEstudioOfertaEducativaInstitucionId(
            Long id,
            Long institucionId
    );
    
    Optional<MateriaPlanEstudio> findByPlanEstudioIdAndMateriaId(
            Long planEstudioId,
            Long materiaId
    );

    boolean existsByPlanEstudioIdAndMateriaId(
            Long planEstudioId,
            Long materiaId
    );
}
