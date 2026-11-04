
package ar.codigomariano.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.AdministradorGeneral;

public interface AdministradorGeneralRepository
        extends JpaRepository<AdministradorGeneral, Long> {

    Optional<AdministradorGeneral> findByDni(String dni);

}
