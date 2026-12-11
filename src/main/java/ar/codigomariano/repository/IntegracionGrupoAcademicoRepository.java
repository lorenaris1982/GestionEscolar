
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.EstadoIntegracionGrupo;
import ar.codigomariano.ejemplo1.domain.IntegracionGrupoAcademico;

public interface IntegracionGrupoAcademicoRepository
        extends JpaRepository<IntegracionGrupoAcademico, Long> {

    List<IntegracionGrupoAcademico> findByInscripcionId(
            Long inscripcionId);

    List<IntegracionGrupoAcademico> findByInscripcionIdAndEstado(
            Long inscripcionId,
            EstadoIntegracionGrupo estado);

    List<IntegracionGrupoAcademico>
            findByInscripcionIdOrderByFechaIngresoAscIdAsc(
                    Long inscripcionId);

    List<IntegracionGrupoAcademico> findByInscripcionAlumnoId(
            Long alumnoId);

    List<IntegracionGrupoAcademico>
            findByInscripcionAlumnoIdOrderByFechaIngresoAscIdAsc(
                    Long alumnoId);

    List<IntegracionGrupoAcademico>
            findByInscripcionPeriodoLectivoId(
                    Long periodoLectivoId);

    List<IntegracionGrupoAcademico> findByGrupoAcademicoId(
            Long grupoAcademicoId);

    List<IntegracionGrupoAcademico>
            findByGrupoAcademicoIdAndInscripcionPeriodoLectivoId(
                    Long grupoAcademicoId,
                    Long periodoLectivoId);

    List<IntegracionGrupoAcademico>
            findByGrupoAcademicoIdAndInscripcionPeriodoLectivoIdAndEstado(
                    Long grupoAcademicoId,
                    Long periodoLectivoId,
                    EstadoIntegracionGrupo estado);

    List<IntegracionGrupoAcademico>
            findByInscripcionAlumnoPerfilUsuarioInstitucionId(
                    Long institucionId);

    List<IntegracionGrupoAcademico>
            findByInscripcionIdAndGrupoAcademicoId(
                    Long inscripcionId,
                    Long grupoAcademicoId);
}

