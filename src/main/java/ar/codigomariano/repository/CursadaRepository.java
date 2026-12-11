
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Cursada;
import ar.codigomariano.ejemplo1.domain.EstadoCursada;

public interface CursadaRepository extends JpaRepository<Cursada, Long> {

    List<Cursada> findByInscripcionId(Long inscripcionId);

    List<Cursada> findByInscripcionAlumnoId(Long alumnoId);

    List<Cursada> findByInscripcionIdAndEstado(
            Long inscripcionId,
            EstadoCursada estado);

    List<Cursada> findByMateriaPlanEstudioId(
            Long materiaPlanEstudioId);

    List<Cursada> findByGrupoAcademicoIdAndPeriodoLectivoId(
            Long grupoAcademicoId,
            Long periodoLectivoId);

    List<Cursada> findByInscripcionAlumnoPerfilUsuarioInstitucionId(
            Long institucionId);

    Optional<Cursada> findByInscripcionIdAndMateriaPlanEstudioIdAndPeriodoLectivoId(
            Long inscripcionId,
            Long materiaPlanEstudioId,
            Long periodoLectivoId);

    boolean existsByInscripcionIdAndMateriaPlanEstudioIdAndPeriodoLectivoId(
            Long inscripcionId,
            Long materiaPlanEstudioId,
            Long periodoLectivoId);
    
    List<Cursada> findByInscripcionAlumnoIdOrderByFechaInicioAscIdAsc(
            Long alumnoId
    );
    
    List<Cursada> findByInscripcionAlumnoPerfilUsuarioInstitucionIdOrderByFechaInicioAscIdAsc(
            Long institucionId
    );
}
