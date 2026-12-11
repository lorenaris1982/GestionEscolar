
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.AsignacionPreceptor;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionPreceptor;

public interface AsignacionPreceptorRepository
        extends JpaRepository<AsignacionPreceptor, Long> {

    List<AsignacionPreceptor> findByPerfilUsuarioId(
            Long perfilUsuarioId);

    List<AsignacionPreceptor> findByPerfilUsuarioIdAndPeriodoLectivoId(
            Long perfilUsuarioId,
            Long periodoLectivoId);

    List<AsignacionPreceptor> findByGrupoAcademicoId(
            Long grupoAcademicoId);

    List<AsignacionPreceptor> findByGrupoAcademicoIdAndPeriodoLectivoId(
            Long grupoAcademicoId,
            Long periodoLectivoId);

    List<AsignacionPreceptor>
            findByGrupoAcademicoIdAndPeriodoLectivoIdAndEstado(
                    Long grupoAcademicoId,
                    Long periodoLectivoId,
                    EstadoAsignacionPreceptor estado);

    List<AsignacionPreceptor>
            findByPerfilUsuarioInstitucionId(Long institucionId);

    boolean existsByPerfilUsuarioIdAndGrupoAcademicoIdAndPeriodoLectivoId(
            Long perfilUsuarioId,
            Long grupoAcademicoId,
            Long periodoLectivoId);
}
