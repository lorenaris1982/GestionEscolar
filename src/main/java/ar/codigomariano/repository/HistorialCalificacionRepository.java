
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.codigomariano.ejemplo1.domain.HistorialCalificacion;
import ar.codigomariano.ejemplo1.domain.TipoCambioCalificacion;

@Repository
public interface HistorialCalificacionRepository
        extends JpaRepository<HistorialCalificacion, Long> {

    List<HistorialCalificacion> findByCalificacionIdOrderByFechaCambioDesc(
            Long calificacionId
    );

    List<HistorialCalificacion>
            findByCalificacionCursadaInscripcionAlumnoIdOrderByFechaCambioDesc(
                    Long alumnoId
            );

    List<HistorialCalificacion>
            findByCalificacionCursadaInscripcionAlumnoPerfilUsuarioInstitucionIdOrderByFechaCambioDesc(
                    Long institucionId
            );

    List<HistorialCalificacion>
            findByPerfilUsuarioIdOrderByFechaCambioDesc(
                    Long perfilUsuarioId
            );

    List<HistorialCalificacion> findByTipoCambio(
            TipoCambioCalificacion tipoCambio
    );
}
