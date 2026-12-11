
package ar.codigomariano.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.InstitucionRepository;

@Service
public class AdministradorInstitucionalService {

    private final IdentidadUsuarioService identidadUsuarioService;
    private final InstitucionRepository institucionRepository;
    private final PerfilUsuarioService perfilUsuarioService;
    private final HistorialPerfilUsuarioService historialService;

    public AdministradorInstitucionalService(
            IdentidadUsuarioService identidadUsuarioService,
            InstitucionRepository institucionRepository,
            PerfilUsuarioService perfilUsuarioService,
            HistorialPerfilUsuarioService historialService) {

        this.identidadUsuarioService = identidadUsuarioService;
        this.institucionRepository = institucionRepository;
        this.perfilUsuarioService = perfilUsuarioService;
        this.historialService = historialService;
    }

    @Transactional
    public PerfilUsuario registrarAdministradorInstitucional(
            String nombre,
            String apellido,
            String dni,
            String contrasena,
            Long institucionId,
            Long organizacionId,
            String responsableDni,
            String responsableRol) {

        if (nombre == null || nombre.isBlank()
                || apellido == null || apellido.isBlank()
                || dni == null || dni.isBlank()
                || contrasena == null || contrasena.length() < 8
                || institucionId == null
                || organizacionId == null
                || responsableDni == null || responsableDni.isBlank()
                || responsableRol == null || responsableRol.isBlank()) {

            throw new IllegalArgumentException(
                    "Todos los datos son obligatorios y la contraseña debe tener al menos 8 caracteres."
            );
        }

        if (!RolUsuario.ADMINISTRADOR_ORGANIZACION.name()
                .equals(responsableRol)) {
            throw new IllegalArgumentException(
                    "El responsable debe ser un Administrador de Organización."
            );
        }

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Institución no encontrada."
                        ));

        Organizacion organizacion = institucion.getOrganizacion();

        if (organizacion == null
                || !organizacion.getId().equals(organizacionId)) {
            throw new IllegalArgumentException(
                    "La institución no pertenece a esta organización."
            );
        }

        if (!institucion.isActiva() || !organizacion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución y su organización deben estar activas."
            );
        }

        IdentidadUsuario identidad =
                identidadUsuarioService.obtenerOCrearIdentidad(
                        nombre,
                        apellido,
                        dni,
                        contrasena
                );

        PerfilUsuario perfil = perfilUsuarioService.asignarPerfil(
                identidad.getId(),
                RolUsuario.ADMINISTRADOR_INSTITUCIONAL,
                organizacion,
                institucion,
                null
        );

        historialService.registrarMovimiento(
                perfil,
                "CREACION",
                responsableDni,
                responsableRol
        );

        return perfil;
    }
}

