
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.UnidadAcademica;

public interface UnidadAcademicaRepository
        extends JpaRepository<UnidadAcademica, Long> {

    List<UnidadAcademica> findByInstitucionId(Long institucionId);

    List<UnidadAcademica> findByInstitucionIdAndActivaTrue(
            Long institucionId
    );

    List<UnidadAcademica> findByUnidadPadreId(Long unidadPadreId);

    List<UnidadAcademica> findByUnidadPadreIdAndActivaTrue(
            Long unidadPadreId
    );

    List<UnidadAcademica> findByInstitucionIdAndUnidadPadreIsNull(
            Long institucionId
    );

    boolean existsByInstitucionIdAndNombreIgnoreCase(
            Long institucionId,
            String nombre
    );
}
