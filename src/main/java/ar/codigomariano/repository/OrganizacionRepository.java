
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.Pais;

public interface OrganizacionRepository
        extends JpaRepository<Organizacion, Long> {

    List<Organizacion> findByPais(Pais pais);

    List<Organizacion> findByPaisId(Long paisId);

    List<Organizacion> findByNombreContainingIgnoreCase(String nombre);
}
