
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.EstadoInscripcion;
import ar.codigomariano.ejemplo1.domain.Inscripcion;

public interface InscripcionRepository
        extends JpaRepository<Inscripcion, Long> {

    List<Inscripcion> findByAlumnoId(Long alumnoId);

    List<Inscripcion> findByAlumnoIdAndEstado(
            Long alumnoId,
            EstadoInscripcion estado);

    List<Inscripcion> findByOfertaEducativaId(Long ofertaEducativaId);

    List<Inscripcion> findByPeriodoLectivoId(Long periodoLectivoId);

    List<Inscripcion> findByAlumnoPerfilUsuarioInstitucionId(
            Long institucionId);

    Optional<Inscripcion> findByIdAndAlumnoPerfilUsuarioInstitucionId(
            Long id,
            Long institucionId);

    boolean existsByAlumnoIdAndOfertaEducativaIdAndPeriodoLectivoIdAndEstado(
            Long alumnoId,
            Long ofertaEducativaId,
            Long periodoLectivoId,
            EstadoInscripcion estado);

    List<Inscripcion> findByAlumnoIdOrderByFechaInscripcionDesc(
            Long alumnoId
    );

    @EntityGraph(attributePaths = {
            "alumno",
            "alumno.perfilUsuario",
            "alumno.perfilUsuario.identidadUsuario",
            "ofertaEducativa",
            "periodoLectivo",
            "planEstudio"
    })
    List<Inscripcion> findByAlumnoPerfilUsuarioInstitucionIdOrderByFechaInscripcionDesc(
            Long institucionId
    );
}
