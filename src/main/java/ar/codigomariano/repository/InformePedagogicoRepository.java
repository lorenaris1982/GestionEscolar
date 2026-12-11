
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.codigomariano.ejemplo1.domain.InformePedagogico;
import ar.codigomariano.ejemplo1.domain.EstadoInformePedagogico;

@Repository
public interface InformePedagogicoRepository
        extends JpaRepository<InformePedagogico, Long> {

    // Informes de una inscripción
    List<InformePedagogico>
            findByInscripcionIdOrderByFechaElaboracionDesc(
                    Long inscripcionId
            );

    // Informes de un alumno
    List<InformePedagogico>
            findByInscripcionAlumnoIdOrderByFechaElaboracionDesc(
                    Long alumnoId
            );

    // Informes de un período lectivo
    List<InformePedagogico>
            findByInscripcionPeriodoLectivoIdOrderByFechaElaboracionDesc(
                    Long periodoLectivoId
            );

    // Informes de una institución
    List<InformePedagogico>
            findByInscripcionAlumnoPerfilUsuarioInstitucionIdOrderByFechaElaboracionDesc(
                    Long institucionId
            );

    // Informes elaborados por un perfil
    List<InformePedagogico>
            findByPerfilUsuarioIdOrderByFechaElaboracionDesc(
                    Long perfilUsuarioId
            );

    // Informes según su estado
    List<InformePedagogico>
            findByEstadoOrderByFechaElaboracionDesc(
                    EstadoInformePedagogico estado
            );

    // Verificar si una inscripción tiene algún informe
    boolean existsByInscripcionId(Long inscripcionId);

    // Verificar si un profesor ya elaboró un informe
    // para una inscripción determinada
    boolean existsByInscripcionIdAndPerfilUsuarioId(
            Long inscripcionId,
            Long perfilUsuarioId
    );
}
