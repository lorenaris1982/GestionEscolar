
package ar.codigomariano.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.IdentidadUsuarioRepository;
import ar.codigomariano.repository.OrganizacionRepository;

@Service
public class AdministradorOrganizacionService {

    private final IdentidadUsuarioRepository identidadRepository;
    private final OrganizacionRepository organizacionRepository;
    private final PerfilUsuarioService perfilUsuarioService;
    private final PasswordEncoder passwordEncoder;

    public AdministradorOrganizacionService(
            IdentidadUsuarioRepository identidadRepository,
            OrganizacionRepository organizacionRepository,
            PerfilUsuarioService perfilUsuarioService,
            PasswordEncoder passwordEncoder) {

        this.identidadRepository = identidadRepository;
        this.organizacionRepository = organizacionRepository;
        this.perfilUsuarioService = perfilUsuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public PerfilUsuario registrarAdministradorOrganizacion(
            String nombre,
            String apellido,
            String dni,
            String contrasena,
            Long organizacionId) {

        if (nombre == null || nombre.isBlank()
                || apellido == null || apellido.isBlank()
                || dni == null || dni.isBlank()
                || contrasena == null || contrasena.isBlank()) {

            throw new IllegalArgumentException(
                    "Todos los datos personales son obligatorios."
            );
        }

        Organizacion organizacion = organizacionRepository
                .findById(organizacionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Organización no encontrada."
                        ));

        if (!organizacion.isActiva()) {
            throw new IllegalArgumentException(
                    "No se puede asignar un administrador a una organización inactiva."
            );
        }

        IdentidadUsuario identidad = identidadRepository
                .findByDni(dni)
                .orElseGet(() -> {

                    String contrasenaCodificada =
                            passwordEncoder.encode(contrasena);

                    IdentidadUsuario nuevaIdentidad =
                            new IdentidadUsuario(
                                    nombre,
                                    apellido,
                                    dni,
                                    contrasenaCodificada
                            );

                    nuevaIdentidad.activar();

                    return identidadRepository.save(nuevaIdentidad);
                });

        return perfilUsuarioService.asignarPerfil(
                identidad.getId(),
                RolUsuario.ADMINISTRADOR_ORGANIZACION,
                organizacion,
                null,
                null
        );
    }
}

