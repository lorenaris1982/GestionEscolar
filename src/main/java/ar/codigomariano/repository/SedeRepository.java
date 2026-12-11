
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Sede;

public interface SedeRepository extends JpaRepository<Sede, Long> {

    List<Sede> findByInstitucionId(Long institucionId);

    List<Sede> findByInstitucionIdAndActivaTrue(Long institucionId);

    List<Sede> findByLocalidadId(Long localidadId);

    List<Sede> findByNombreContainingIgnoreCase(String nombre);
}

