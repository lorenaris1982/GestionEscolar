/*package ar.codigomariano.service;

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
}*/


package ar.codigomariano.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.repository.IdentidadUsuarioRepository;

@Service
public class IdentidadUsuarioService {

    private final IdentidadUsuarioRepository identidadRepository;
    private final PasswordEncoder passwordEncoder;

    public IdentidadUsuarioService(
            IdentidadUsuarioRepository identidadRepository,
            PasswordEncoder passwordEncoder) {
        this.identidadRepository = identidadRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public IdentidadUsuario obtenerOCrearIdentidad(
            String dni, String contrasena) {

        return identidadRepository.findByDni(dni)
                .orElseGet(() -> {
                    String contrasenaCodificada =
                            passwordEncoder.encode(contrasena);

                    IdentidadUsuario identidad =
                            new IdentidadUsuario(
                                    dni,
                                    contrasenaCodificada
                            );

                    identidad.activar();

                    return identidadRepository.save(identidad);
                });
    }
    
    @Transactional
    public IdentidadUsuario obtenerOCrearIdentidad(
            String nombre,
            String apellido,
            String dni,
            String contrasena) {

        return identidadRepository.findByDni(dni)
                .orElseGet(() -> {
                    String contrasenaCodificada =
                            passwordEncoder.encode(contrasena);

                    IdentidadUsuario identidad =
                            new IdentidadUsuario(
                                    nombre,
                                    apellido,
                                    dni,
                                    contrasenaCodificada
                            );

                    identidad.activar();

                    return identidadRepository.save(identidad);
                });
    }
}
