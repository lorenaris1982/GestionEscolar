
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.codigomariano.ejemplo1.domain.DimensionSeguimiento;
import ar.codigomariano.ejemplo1.domain.RegistroSeguimiento;
import ar.codigomariano.ejemplo1.domain.TipoRegistroSeguimiento;

@Repository
public interface RegistroSeguimientoRepository
        extends JpaRepository<RegistroSeguimiento, Long> {

    List<RegistroSeguimiento>
            findByIntegracionGrupoAcademicoIdOrderByFechaDesc(
                    Long integracionGrupoAcademicoId);

    List<RegistroSeguimiento>
            findByIntegracionGrupoAcademicoInscripcionAlumnoIdOrderByFechaDesc(
                    Long alumnoId);

    List<RegistroSeguimiento>
            findByIntegracionGrupoAcademicoGrupoAcademicoIdOrderByFechaDesc(
                    Long grupoAcademicoId);

    List<RegistroSeguimiento>
            findByIntegracionGrupoAcademicoInscripcionPeriodoLectivoIdOrderByFechaDesc(
                    Long periodoLectivoId);

    List<RegistroSeguimiento>
            findByIntegracionGrupoAcademicoInscripcionAlumnoPerfilUsuarioInstitucionIdOrderByFechaDesc(
                    Long institucionId);

    List<RegistroSeguimiento>
            findByPerfilUsuarioIdOrderByFechaRegistroDesc(
                    Long perfilUsuarioId);

    List<RegistroSeguimiento>
            findByDimensionOrderByFechaDesc(
                    DimensionSeguimiento dimension);

    List<RegistroSeguimiento>
            findByTipoRegistroOrderByFechaDesc(
                    TipoRegistroSeguimiento tipoRegistro);
}
