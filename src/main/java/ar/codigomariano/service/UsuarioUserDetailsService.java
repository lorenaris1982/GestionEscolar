
package ar.codigomariano.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import ar.codigomariano.repository.AlumnoRepository;
import ar.codigomariano.repository.AdministradorGeneralRepository;
import ar.codigomariano.repository.IdentidadUsuarioRepository;

@Service
public class UsuarioUserDetailsService implements UserDetailsService {

    private final AlumnoRepository alumnoRepository;
    private final AdministradorGeneralRepository administradorRepository;
    private final IdentidadUsuarioRepository identidadUsuarioRepository;

    public UsuarioUserDetailsService(
            AlumnoRepository alumnoRepository,
            AdministradorGeneralRepository administradorRepository, IdentidadUsuarioRepository identidadUsuarioRepository) {

        this.alumnoRepository = alumnoRepository;
        this.administradorRepository = administradorRepository;
        this.identidadUsuarioRepository = identidadUsuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String dni)
            throws UsernameNotFoundException {

        var identidad = identidadUsuarioRepository.findByDni(dni)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Usuario no encontrado"));

        return User.withUsername(identidad.getDni())
                .password(identidad.getContrasena())
                .authorities("ROLE_USUARIO")
                .build();
    }

        
}

