
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.AsignacionDocente;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionDocente;

public interface AsignacionDocenteRepository
        extends JpaRepository<AsignacionDocente, Long> {

    List<AsignacionDocente> findByProfesorId(
            Long profesorId
    );

    List<AsignacionDocente> findByProfesorIdAndPeriodoLectivoId(
            Long profesorId,
            Long periodoLectivoId
    );
  
    List<AsignacionDocente> findByMateriaPlanEstudioId(
            Long materiaPlanEstudioId
    );

    List<AsignacionDocente> findByGrupoAcademicoIdAndPeriodoLectivoId(
            Long grupoAcademicoId,
            Long periodoLectivoId
    );

    List<AsignacionDocente> findByGrupoAcademicoIdAndPeriodoLectivoIdAndEstado(
            Long grupoAcademicoId,
            Long periodoLectivoId,
            EstadoAsignacionDocente estado
    );

    List<AsignacionDocente> findByProfesorPerfilUsuarioInstitucionId(
            Long institucionId
    );

    boolean existsByProfesorIdAndMateriaPlanEstudioIdAndGrupoAcademicoIdAndPeriodoLectivoIdAndEstadoNot(
            Long profesorId,
            Long materiaPlanEstudioId,
            Long grupoAcademicoId,
            Long periodoLectivoId,
            EstadoAsignacionDocente estado
    );
}
