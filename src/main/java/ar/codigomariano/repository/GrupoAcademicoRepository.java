
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.GrupoAcademico;

public interface GrupoAcademicoRepository
        extends JpaRepository<GrupoAcademico, Long> {

    List<GrupoAcademico> findByOfertaEducativaId(
            Long ofertaEducativaId
    );

    List<GrupoAcademico> findByOfertaEducativaIdAndActivoTrue(
            Long ofertaEducativaId
    );

    List<GrupoAcademico> findBySedeId(Long sedeId);

    List<GrupoAcademico> findBySedeIdAndActivoTrue(Long sedeId);

    List<GrupoAcademico> findByGrupoPadreId(Long grupoPadreId);

    List<GrupoAcademico> findByGrupoPadreIdAndActivoTrue(
            Long grupoPadreId
    );

    List<GrupoAcademico> findByOfertaEducativaIdAndGrupoPadreIsNull(
            Long ofertaEducativaId
    );

    boolean existsByOfertaEducativaIdAndCodigoIgnoreCase(
            Long ofertaEducativaId,
            String codigo
    );
    
    List<GrupoAcademico> findByOfertaEducativaIdAndGrupoPadreIsNullAndActivoTrue(
            Long ofertaEducativaId
    );
}
