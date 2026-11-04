package ar.codigomariano.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.repository.IdentidadUsuarioRepository;

@Service
public class IdentidadUsuarioService {

    private final IdentidadUsuarioRepository identidadRepository;

    public IdentidadUsuarioService(
            IdentidadUsuarioRepository identidadRepository) {
        this.identidadRepository = identidadRepository;
    }

    @Transactional
    public IdentidadUsuario obtenerOCrearIdentidad(
            String dni, String contrasena) {

        return identidadRepository.findByDni(dni)
                .orElseGet(() ->
                        identidadRepository.save(
                                new IdentidadUsuario(dni, contrasena)
                        )
                );
    }
}