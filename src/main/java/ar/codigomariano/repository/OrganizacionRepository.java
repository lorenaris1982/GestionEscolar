package ar.codigomariano.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.Pais;

public interface OrganizacionRepository
        extends JpaRepository<Organizacion, Long> {

    Optional<Organizacion> findByPais(Pais pais);

    Optional<Organizacion> findByPaisId(Long paisId);

    boolean existsByPaisId(Long paisId);

    List<Organizacion> findByNombreContainingIgnoreCase(String nombre);
}