
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Materia;

public interface MateriaRepository extends JpaRepository<Materia, Long> {

    // Listar todas las materias de una institución.
    List<Materia> findByInstitucionId(Long institucionId);

    // Listar solamente las materias activas de una institución.
    List<Materia> findByInstitucionIdAndActivaTrue(Long institucionId);

    // Buscar una materia dentro de una institución determinada.
    Optional<Materia> findByIdAndInstitucionId(
            Long id,
            Long institucionId
    );

    // Verificar si ya existe un código dentro de la institución.
    boolean existsByInstitucionIdAndCodigo(
            Long institucionId,
            String codigo
    );
}
