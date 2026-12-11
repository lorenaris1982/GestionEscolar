
package ar.codigomariano.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.codigomariano.ejemplo1.domain.Asistencia;
import ar.codigomariano.ejemplo1.domain.EstadoAsistencia;

@Repository
public interface AsistenciaRepository
        extends JpaRepository<Asistencia, Long> {

    List<Asistencia> findByIntegracionGrupoAcademicoId(
            Long integracionGrupoAcademicoId
    );

    
    List<Asistencia> findByFecha(LocalDate fecha);

    List<Asistencia> findByFechaAndEstado(
            LocalDate fecha,
            EstadoAsistencia estado
    );

    List<Asistencia> findByIntegracionGrupoAcademicoGrupoAcademicoIdAndFecha(
            Long grupoAcademicoId,
            LocalDate fecha
    );

    List<Asistencia> findByIntegracionGrupoAcademicoInscripcionPeriodoLectivoId(
            Long periodoLectivoId
    );

    List<Asistencia> findByIntegracionGrupoAcademicoInscripcionAlumnoId(
            Long alumnoId
    );

    List<Asistencia> findByPerfilUsuarioId(Long perfilUsuarioId);

    Optional<Asistencia> findByIntegracionGrupoAcademicoIdAndFecha(
            Long integracionGrupoAcademicoId,
            LocalDate fecha
    );

    boolean existsByIntegracionGrupoAcademicoIdAndFecha(
            Long integracionGrupoAcademicoId,
            LocalDate fecha
    );
}
