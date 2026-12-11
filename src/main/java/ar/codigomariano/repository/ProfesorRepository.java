
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Profesor;

public interface ProfesorRepository extends JpaRepository<Profesor, Long> {

    Optional<Profesor> findByPerfilUsuarioIdentidadUsuarioDni(String dni);

    List<Profesor> findByPerfilUsuarioInstitucionId(Long institucionId);

    Optional<Profesor> findByPerfilUsuarioId(Long perfilUsuarioId);
}
