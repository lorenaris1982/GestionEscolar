
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.PeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.EstadoPeriodoLectivo;

public interface PeriodoLectivoRepository
        extends JpaRepository<PeriodoLectivo, Long> {

    List<PeriodoLectivo> findByOfertaEducativaId(
            Long ofertaEducativaId);

    List<PeriodoLectivo> findByOfertaEducativaIdAndEstado(
            Long ofertaEducativaId,
            EstadoPeriodoLectivo estado);

    boolean existsByOfertaEducativaIdAndNombreIgnoreCase(
            Long ofertaEducativaId,
            String nombre);
}

