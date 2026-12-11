
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Alumno;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    Optional<Alumno> findByPerfilUsuarioId(Long perfilUsuarioId);

    List<Alumno> findByPerfilUsuarioInstitucionId(Long institucionId);

    Optional<Alumno> findByPerfilUsuarioInstitucionIdAndPerfilUsuarioIdentidadUsuarioDni(
            Long institucionId,
            String dni
    );
    
 
    
    Optional<Alumno> findByIdAndPerfilUsuarioInstitucionId(
            Long alumnoId,
            Long institucionId);
    
    List<Alumno> findByPerfilUsuarioSedeId(Long sedeId);
}

