
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.codigomariano.ejemplo1.domain.Evaluacion;
import ar.codigomariano.ejemplo1.domain.EstadoEvaluacion;

@Repository
public interface EvaluacionRepository
        extends JpaRepository<Evaluacion, Long> {

    List<Evaluacion> findByAsignacionDocenteId(
            Long asignacionDocenteId
    );

    List<Evaluacion> findByAsignacionDocenteIdAndEstado(
            Long asignacionDocenteId,
            EstadoEvaluacion estado
    );

    List<Evaluacion> findByAsignacionDocenteGrupoAcademicoId(
            Long grupoAcademicoId
    );

    List<Evaluacion> findByAsignacionDocentePeriodoLectivoId(
            Long periodoLectivoId
    );

    List<Evaluacion> findByAsignacionDocenteProfesorId(
            Long profesorId
    );

    List<Evaluacion> findByAsignacionDocenteProfesorPerfilUsuarioInstitucionId(
            Long institucionId
    );

    Optional<Evaluacion>
            findByIdAndAsignacionDocenteProfesorPerfilUsuarioInstitucionId(
                    Long id,
                    Long institucionId
            );

    List<Evaluacion> findByEscalaCalificacionId(
            Long escalaCalificacionId
    );
}
