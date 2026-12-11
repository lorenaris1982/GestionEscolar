package ar.codigomariano.repository;

import java.util.Optional;


import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IdentidadUsuarioRepository
        extends JpaRepository<IdentidadUsuario, Long> {

    Optional<IdentidadUsuario> findByDni(String dni);
    
    List<IdentidadUsuario>
    findDistinctByPerfiles_Institucion_IdAndPerfiles_ActivoTrue(
            Long institucionId);
    
    @Query("""
    	    SELECT DISTINCT i
    	    FROM IdentidadUsuario i
    	    JOIN i.perfiles p
    	    WHERE p.institucion.id = :institucionId
    	      AND p.activo = true
    	      AND (
    	          LOWER(i.dni) LIKE LOWER(CONCAT('%', :busqueda, '%'))
    	          OR LOWER(i.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))
    	          OR LOWER(i.apellido) LIKE LOWER(CONCAT('%', :busqueda, '%'))
    	      )
    	    """)
    	List<IdentidadUsuario> buscarPorInstitucion(
    	        @Param("institucionId") Long institucionId,
    	        @Param("busqueda") String busqueda
    	);
    
    List<IdentidadUsuario>
    findDistinctByPerfiles_Sede_IdAndPerfiles_ActivoTrue(Long sedeId);

    @Query("""
        SELECT DISTINCT i
        FROM IdentidadUsuario i
        JOIN i.perfiles p
        WHERE p.sede.id = :sedeId
          AND p.activo = true
          AND (
              LOWER(i.dni) LIKE LOWER(CONCAT('%', :busqueda, '%'))
              OR LOWER(i.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))
              OR LOWER(i.apellido) LIKE LOWER(CONCAT('%', :busqueda, '%'))
          )
        """)
    List<IdentidadUsuario> buscarPorSede(
            @Param("sedeId") Long sedeId,
            @Param("busqueda") String busqueda
    );
    
}