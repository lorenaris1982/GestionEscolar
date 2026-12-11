
package ar.codigomariano.service;

import java.util.Collections;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Usuario;
import ar.codigomariano.repository.IdentidadUsuarioRepository;

@Service
public class UsuarioUserDetailsService implements UserDetailsService {

    private final IdentidadUsuarioRepository identidadUsuarioRepository;

    public UsuarioUserDetailsService(
            IdentidadUsuarioRepository identidadUsuarioRepository) {

        this.identidadUsuarioRepository = identidadUsuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String dni)
            throws UsernameNotFoundException {

        var identidad = identidadUsuarioRepository.findByDni(dni)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuario no encontrado."
                        ));

        if (!Usuario.ESTADO_ACTIVO.equals(identidad.getEstado())) {
            throw new UsernameNotFoundException(
                    "La identidad no se encuentra activa."
            );
        }

        return User.withUsername(identidad.getDni())
                .password(identidad.getContrasena())
                .authorities(Collections.emptyList())
                .build();
    }
}

