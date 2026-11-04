package ar.codigomariano.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;

public interface IdentidadUsuarioRepository
        extends JpaRepository<IdentidadUsuario, Long> {

    Optional<IdentidadUsuario> findByDni(String dni);
}