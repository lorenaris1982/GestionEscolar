
package ar.codigomariano.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.repository.AdministradorGeneralRepository;

@Service
public class AutenticacionUserDetailsService
        implements UserDetailsService {

    private final AdministradorGeneralRepository administradorRepository;
    private final AdministradorGeneralUserDetailsService administradorGeneralService;
    private final UsuarioUserDetailsService usuarioUserDetailsService;

    public AutenticacionUserDetailsService(
            AdministradorGeneralRepository administradorRepository,
            AdministradorGeneralUserDetailsService administradorGeneralService,
            UsuarioUserDetailsService usuarioUserDetailsService) {

        this.administradorRepository = administradorRepository;
        this.administradorGeneralService = administradorGeneralService;
        this.usuarioUserDetailsService = usuarioUserDetailsService;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String dni)
            throws UsernameNotFoundException {

        if (administradorRepository.findByDni(dni).isPresent()) {
            return administradorGeneralService.loadUserByUsername(dni);
        }

        return usuarioUserDetailsService.loadUserByUsername(dni);
    }
}
