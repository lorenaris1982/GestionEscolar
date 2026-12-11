
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Carrera;

public interface CarreraRepository extends JpaRepository<Carrera, Long> {

    List<Carrera> findByOfertaEducativaId(Long ofertaEducativaId);

    List<Carrera> findByOfertaEducativaIdAndActivaTrue(
            Long ofertaEducativaId
    );

    List<Carrera> findByUnidadAcademicaId(Long unidadAcademicaId);

    List<Carrera> findByUnidadAcademicaIdAndActivaTrue(
            Long unidadAcademicaId
    );

    Optional<Carrera> findByIdAndOfertaEducativaInstitucionId(
            Long id,
            Long institucionId
    );

    boolean existsByOfertaEducativaIdAndCodigoIgnoreCase(
            Long ofertaEducativaId,
            String codigo
    );
}
