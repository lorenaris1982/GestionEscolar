
package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Localidad;

public interface LocalidadRepository
        extends JpaRepository<Localidad, Long> {

    List<Localidad> findByProvinciaId(Long provinciaId);

    List<Localidad> findByNombreContainingIgnoreCase(String nombre);
}
