
package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;

public interface PerfilUsuarioRepository
        extends JpaRepository<PerfilUsuario, Long> {

    List<PerfilUsuario> findByIdentidadUsuarioDniAndActivoTrue(
            String dni
    );

    Optional<PerfilUsuario> findByIdAndIdentidadUsuarioDniAndActivoTrue(
            Long id,
            String dni
    );


@EntityGraph(attributePaths = {
        "identidadUsuario",
        "organizacion",
        "institucion",
        "sede"
})
Optional<PerfilUsuario> findWithAmbitosById(Long id);


    @EntityGraph(attributePaths = {
            "identidadUsuario",
            "organizacion",
            "institucion",
            "sede"
    })
    List<PerfilUsuario> findByRolAndOrganizacionId(
            RolUsuario rol,
            Long organizacionId
    );
    
    @EntityGraph(attributePaths = {
            "identidadUsuario",
            "organizacion",
            "institucion",
            "sede"
    })
    List<PerfilUsuario> findByRolAndInstitucionIdAndActivoTrue(
            RolUsuario rol,
            Long institucionId
    );
}

