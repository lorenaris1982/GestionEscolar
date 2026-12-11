package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.NivelEducativo;

public interface OfertaEducativaRepository
        extends JpaRepository<OfertaEducativa, Long> {

    List<OfertaEducativa> findByInstitucionId(Long institucionId);

    List<OfertaEducativa> findByInstitucionIdAndActivaTrue(Long institucionId);

    List<OfertaEducativa> findBySedeId(Long sedeId);

    List<OfertaEducativa> findBySedeIdAndActivaTrue(Long sedeId);

    List<OfertaEducativa> findByNivelEducativo(
            NivelEducativo nivelEducativo);

    boolean existsByInstitucionIdAndNivelEducativoAndSedeIsNullAndActivaTrue(
            Long institucionId,
            NivelEducativo nivelEducativo);

    boolean existsByInstitucionIdAndSedeIdAndNivelEducativoAndActivaTrue(
            Long institucionId,
            Long sedeId,
            NivelEducativo nivelEducativo);
}