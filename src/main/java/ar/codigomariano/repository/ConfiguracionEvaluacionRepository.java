
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.codigomariano.ejemplo1.domain.ConfiguracionEvaluacion;
import ar.codigomariano.ejemplo1.domain.NivelEducativo;

@Repository
public interface ConfiguracionEvaluacionRepository
        extends JpaRepository<ConfiguracionEvaluacion, Long> {

    List<ConfiguracionEvaluacion> findByInstitucionId(
            Long institucionId
    );

    List<ConfiguracionEvaluacion> findByInstitucionIdAndActivaTrue(
            Long institucionId
    );

    List<ConfiguracionEvaluacion> findByInstitucionIdAndNivelEducativo(
            Long institucionId,
            NivelEducativo nivelEducativo
    );

    List<ConfiguracionEvaluacion>
            findByInstitucionIdAndNivelEducativoAndActivaTrue(
                    Long institucionId,
                    NivelEducativo nivelEducativo
            );

    boolean existsByInstitucionIdAndNivelEducativoAndNombreIgnoreCase(
            Long institucionId,
            NivelEducativo nivelEducativo,
            String nombre
    );
}
