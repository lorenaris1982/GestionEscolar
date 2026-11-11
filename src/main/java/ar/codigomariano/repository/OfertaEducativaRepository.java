
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.NivelEducativo;

public interface OfertaEducativaRepository
        extends JpaRepository<OfertaEducativa, Long> {

    List<OfertaEducativa> findBySedeId(Long sedeId);

    List<OfertaEducativa> findByNivelEducativo(
            NivelEducativo nivelEducativo);

    List<OfertaEducativa> findBySedeIdAndActivaTrue(Long sedeId);
}
