
package ar.codigomariano.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Pais;

public interface PaisRepository extends JpaRepository<Pais, Long> {

    Optional<Pais> findByCodigoIso(String codigoIso);

    Optional<Pais> findByNombreIgnoreCase(String nombre);
}

