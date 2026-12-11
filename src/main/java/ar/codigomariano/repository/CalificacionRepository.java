
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.codigomariano.ejemplo1.domain.Calificacion;

@Repository
public interface CalificacionRepository
        extends JpaRepository<Calificacion, Long> {

    List<Calificacion> findByEvaluacionId(Long evaluacionId);

    List<Calificacion> findByCursadaId(Long cursadaId);

    List<Calificacion> findByCursadaInscripcionAlumnoId(
            Long alumnoId
    );

    List<Calificacion> findByEvaluacionAsignacionDocenteGrupoAcademicoId(
            Long grupoAcademicoId
    );

    List<Calificacion> findByEvaluacionAsignacionDocentePeriodoLectivoId(
            Long periodoLectivoId
    );

    List<Calificacion>
            findByCursadaInscripcionAlumnoPerfilUsuarioInstitucionId(
                    Long institucionId
            );

    Optional<Calificacion> findByEvaluacionIdAndCursadaId(
            Long evaluacionId,
            Long cursadaId
    );

    boolean existsByEvaluacionIdAndCursadaId(
            Long evaluacionId,
            Long cursadaId
    );
}
