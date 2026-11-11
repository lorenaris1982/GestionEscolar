
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Provincia;

public interface ProvinciaRepository
        extends JpaRepository<Provincia, Long> {

    List<Provincia> findByPaisId(Long paisId);

    List<Provincia> findByNombreContainingIgnoreCase(String nombre);
}
