
package ar.codigomariano.service;

import java.util.Collections;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.AdministradorGeneral;
import ar.codigomariano.repository.AdministradorGeneralRepository;

@Service
public class AdministradorGeneralUserDetailsService
        implements UserDetailsService {

    private final AdministradorGeneralRepository administradorRepository;

    public AdministradorGeneralUserDetailsService(
            AdministradorGeneralRepository administradorRepository) {

        this.administradorRepository = administradorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String dni)
            throws UsernameNotFoundException {

        AdministradorGeneral administrador =
                administradorRepository.findByDni(dni)
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "Administrador General no encontrado."
                                ));

        if (!AdministradorGeneral.ESTADO_ACTIVO.equals(
                administrador.getEstado())) {

            throw new UsernameNotFoundException(
                    "El Administrador General no se encuentra activo."
            );
        }

        return User.withUsername(administrador.getDni())
                .password(administrador.getContrasena())
                .authorities(Collections.emptyList())
                .build();
    }
}
