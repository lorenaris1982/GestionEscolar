
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Institucion;

public interface InstitucionRepository
        extends JpaRepository<Institucion, Long> {

    List<Institucion> findByOrganizacionId(Long organizacionId);

    List<Institucion> findByNombreContainingIgnoreCase(String nombre);
}
