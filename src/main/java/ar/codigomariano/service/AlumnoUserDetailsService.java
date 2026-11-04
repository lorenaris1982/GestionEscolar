
package ar.codigomariano.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import ar.codigomariano.repository.AlumnoRepository;


public class AlumnoUserDetailsService implements UserDetailsService {

    private final AlumnoRepository alumnoRepository;

    public AlumnoUserDetailsService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String dni)
            throws UsernameNotFoundException {

        var alumno = alumnoRepository.findByDni(dni)
                .orElseThrow(() ->
                    new UsernameNotFoundException("Alumno no encontrado"));

        return User.withUsername(alumno.getDni())
                .password(alumno.getContrasena())
                .authorities("ROLE_ALUMNO")
                .build();
    }
}
