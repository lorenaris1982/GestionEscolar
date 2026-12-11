
package ar.codigomariano.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.AdministradorGeneral;
import ar.codigomariano.repository.AdministradorGeneralRepository;

@Service
public class AdministradorGeneralService {

    private final AdministradorGeneralRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;

    public AdministradorGeneralService(
            AdministradorGeneralRepository administradorRepository,
            PasswordEncoder passwordEncoder) {

        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AdministradorGeneral crearAdministradorGeneral(
            String nombre,
            String apellido,
            String dni,
            String contrasena) {

        if (administradorRepository.findByDni(dni).isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe un administrador con ese DNI."
            );
        }

        String contrasenaCodificada =
                passwordEncoder.encode(contrasena);

        AdministradorGeneral administrador =
                new AdministradorGeneral(
                        nombre,
                        apellido,
                        dni,
                        contrasenaCodificada
                );

        administrador.activar();

        return administradorRepository.save(administrador);
    }

    @Transactional(readOnly = true)
    public Optional<AdministradorGeneral> buscarPorDni(String dni) {
        return administradorRepository.findByDni(dni);
    }
}


