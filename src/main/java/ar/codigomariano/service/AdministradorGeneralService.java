
package ar.codigomariano.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.AdministradorGeneral;
import ar.codigomariano.repository.AdministradorGeneralRepository;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;

@Service
public class AdministradorGeneralService {

    private final AdministradorGeneralRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;
    private final IdentidadUsuarioService identidadUsuarioService;

    public AdministradorGeneralService(
            AdministradorGeneralRepository administradorRepository,
            PasswordEncoder passwordEncoder,IdentidadUsuarioService identidadUsuarioService) {

        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
        this.identidadUsuarioService = identidadUsuarioService;
    }

    @Transactional
    public AdministradorGeneral crearAdministradorGeneral(
            String nombre,
            String apellido,
            String dni,
            String contrasena) {

        if (administradorRepository.findByDni(dni).isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe un administrador con ese DNI");
        }

        String contrasenaCodificada = passwordEncoder.encode(contrasena);

        IdentidadUsuario identidad =
                identidadUsuarioService.obtenerOCrearIdentidad(
                        dni,
                        contrasenaCodificada
                );
        
        AdministradorGeneral administrador =
        		new AdministradorGeneral(nombre, apellido, dni,
        		        contrasenaCodificada);

        administrador.setIdentidad(identidad);

        administrador.activar();

        return administradorRepository.save(administrador);
    }
    
    public java.util.Optional<AdministradorGeneral> buscarPorDni(String dni) {
        return administradorRepository.findByDni(dni);
    }
    
   
    
}

