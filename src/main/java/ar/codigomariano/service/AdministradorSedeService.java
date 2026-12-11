
package ar.codigomariano.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.IdentidadUsuarioRepository;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.SedeRepository;

@Service
public class AdministradorSedeService {

    private final IdentidadUsuarioService identidadUsuarioService;
    private final IdentidadUsuarioRepository identidadRepository;
    private final InstitucionRepository institucionRepository;
    private final SedeRepository sedeRepository;
    private final PerfilUsuarioRepository perfilRepository;
    private final PerfilUsuarioService perfilUsuarioService;
    private final HistorialPerfilUsuarioService historialService;

    public AdministradorSedeService(
            IdentidadUsuarioService identidadUsuarioService,
            IdentidadUsuarioRepository identidadRepository,
            InstitucionRepository institucionRepository,
            SedeRepository sedeRepository,
            PerfilUsuarioRepository perfilRepository,
            PerfilUsuarioService perfilUsuarioService,
            HistorialPerfilUsuarioService historialService) {

        this.identidadUsuarioService = identidadUsuarioService;
        this.identidadRepository = identidadRepository;
        this.institucionRepository = institucionRepository;
        this.sedeRepository = sedeRepository;
        this.perfilRepository = perfilRepository;
        this.perfilUsuarioService = perfilUsuarioService;
        this.historialService = historialService;
    }

    @Transactional
    public PerfilUsuario registrarAdministradorSede(
            String nombre,
            String apellido,
            String dni,
            String contrasena,
            Long institucionId,
            Long sedeId,
            Long organizacionId,
            String responsableDni,
            String responsableRol) {

        if (nombre == null || nombre.isBlank()
                || apellido == null || apellido.isBlank()
                || dni == null || dni.isBlank()
                || contrasena == null || contrasena.length() < 8
                || institucionId == null
                || sedeId == null
                || organizacionId == null
                || responsableDni == null || responsableDni.isBlank()
                || responsableRol == null || responsableRol.isBlank()) {

            throw new IllegalArgumentException(
                    "Todos los datos son obligatorios y la contraseña debe tener al menos 8 caracteres."
            );
        }

        validarResponsable(responsableRol);

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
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

        Sede sede = sedeRepository.findById(sedeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sede no encontrada."
                ));

        if (!sede.isActiva()) {
            throw new IllegalArgumentException(
                    "No se puede asignar un administrador a una sede inactiva."
            );
        }

        if (sede.getInstitucion() == null
                || !sede.getInstitucion().getId().equals(institucionId)) {
            throw new IllegalArgumentException(
                    "La sede seleccionada no pertenece a la institución."
            );
        }

        boolean identidadExistente =
                identidadRepository.findByDni(dni).isPresent();

        IdentidadUsuario identidad =
                identidadUsuarioService.obtenerOCrearIdentidad(
                        nombre,
                        apellido,
                        dni,
                        contrasena
                );

        boolean perfilInactivo =
                perfilUsuarioService.existePerfilInactivo(
                        identidad.getId(),
                        RolUsuario.ADMINISTRADOR_SEDE,
                        organizacion,
                        institucion,
                        sede
                );

        PerfilUsuario perfil =
                perfilUsuarioService.asignarOReactivarPerfil(
                        identidad.getId(),
                        RolUsuario.ADMINISTRADOR_SEDE,
                        organizacion,
                        institucion,
                        sede
                );

        String accion;

        if (perfilInactivo) {
            accion = "REACTIVACION";
        } else if (identidadExistente) {
            accion = "ASIGNACION";
        } else {
            accion = "CREACION";
        }

        historialService.registrarMovimiento(
                perfil,
                accion,
                responsableDni,
                responsableRol
        );

        return perfil;
    }

    @Transactional
    public void desactivarAdministradorSede(
            Long perfilId,
            Long organizacionId,
            String responsableDni,
            String responsableRol) {

        validarResponsable(responsableRol);

        PerfilUsuario perfil = obtenerPerfilAdministradorSede(
                perfilId, organizacionId
        );

        if (!perfil.isActivo()) {
            throw new IllegalArgumentException(
                    "El Administrador de Sede ya está inactivo."
            );
        }

        perfil.setActivo(false);
        perfilRepository.save(perfil);

        historialService.registrarMovimiento(
                perfil,
                "DESACTIVACION",
                responsableDni,
                responsableRol
        );
    }

    @Transactional
    public void reactivarAdministradorSede(
            Long perfilId,
            Long organizacionId,
            String responsableDni,
            String responsableRol) {

        validarResponsable(responsableRol);

        PerfilUsuario perfil = obtenerPerfilAdministradorSede(
                perfilId, organizacionId
        );

        if (perfil.isActivo()) {
            throw new IllegalArgumentException(
                    "El Administrador de Sede ya está activo."
            );
        }

        if (!perfil.getOrganizacion().isActiva()
                || !perfil.getInstitucion().isActiva()
                || !perfil.getSede().isActiva()) {
            throw new IllegalArgumentException(
                    "No se puede reactivar el perfil porque su organización, institución o sede está inactiva."
            );
        }

        perfil.setActivo(true);
        perfilRepository.save(perfil);

        historialService.registrarMovimiento(
                perfil,
                "REACTIVACION",
                responsableDni,
                responsableRol
        );
    }

    private PerfilUsuario obtenerPerfilAdministradorSede(
            Long perfilId,
            Long organizacionId) {

        if (perfilId == null || organizacionId == null) {
            throw new IllegalArgumentException(
                    "Faltan datos para identificar el perfil."
            );
        }

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById(perfilId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Administrador de Sede no encontrado."
                ));

        if (perfil.getRol() != RolUsuario.ADMINISTRADOR_SEDE
                || perfil.getOrganizacion() == null
                || perfil.getInstitucion() == null
                || perfil.getSede() == null
                || !perfil.getOrganizacion().getId().equals(organizacionId)) {

            throw new IllegalArgumentException(
                    "El perfil no pertenece a esta organización o no es un Administrador de Sede."
            );
        }

        return perfil;
    }

    private void validarResponsable(String responsableRol) {
        if (!RolUsuario.ADMINISTRADOR_ORGANIZACION.name()
                .equals(responsableRol)) {
            throw new IllegalArgumentException(
                    "El responsable debe ser un Administrador de Organización."
            );
        }
    }
}

