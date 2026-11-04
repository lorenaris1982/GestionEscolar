package ar.codigomariano.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Profesor;
import ar.codigomariano.repository.ProfesorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class ProfesorService {

    private final ProfesorRepository profesorRepository;
    private final IdentidadUsuarioService identidadUsuarioService;
    private final PasswordEncoder passwordEncoder;

    public ProfesorService(
            ProfesorRepository profesorRepository,
            IdentidadUsuarioService identidadUsuarioService,PasswordEncoder passwordEncoder ) {
        this.profesorRepository = profesorRepository;
        this.identidadUsuarioService = identidadUsuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Profesor guardar(Profesor profesor, String contrasena) {

    	String contrasenaCodificada =
    	        passwordEncoder.encode(contrasena);

    	IdentidadUsuario identidad =
    	        identidadUsuarioService.obtenerOCrearIdentidad(
    	                profesor.getDni(),
    	                contrasenaCodificada
    	        );

    	profesor.setIdentidad(identidad);

    	return profesorRepository.save(profesor);
    }
}
