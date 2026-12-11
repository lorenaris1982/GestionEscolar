
package ar.codigomariano.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.AdministradorInstitucionalService;
import ar.codigomariano.service.InstitucionService;

@Controller
@RequestMapping("/admin-organizacion/administradores-institucionales")
public class AdministradoresInstitucionalesOrganizacionController {

    private final PerfilUsuarioRepository perfilRepository;
    private final InstitucionService institucionService;
    private final AdministradorInstitucionalService administradorInstitucionalService;

    public AdministradoresInstitucionalesOrganizacionController(
            PerfilUsuarioRepository perfilRepository,
            InstitucionService institucionService,
            AdministradorInstitucionalService administradorInstitucionalService) {

        this.perfilRepository = perfilRepository;
        this.institucionService = institucionService;
        this.administradorInstitucionalService = administradorInstitucionalService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String mostrarFormulario(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilAdministrador(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long organizacionId = perfil.getOrganizacion().getId();

        List<Institucion> instituciones = institucionService
                .listarInstitucionesPorOrganizacion(organizacionId)
                .stream()
                .filter(Institucion::isActiva)
                .toList();

        model.addAttribute("instituciones", instituciones);
        model.addAttribute(
                "nombreOrganizacion",
                perfil.getOrganizacion().getNombre()
        );

        return "admin-organizacion/administradores-institucionales";
    }

    @PostMapping("/registrar")
    @Transactional
    public String registrar(
            @RequestParam("nombre") String nombre,
            @RequestParam("apellido") String apellido,
            @RequestParam("dni") String dni,
            @RequestParam("contrasena") String contrasena,
            @RequestParam("institucionId") Long institucionId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilAdministrador(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            administradorInstitucionalService.registrarAdministradorInstitucional(
                    nombre,
                    apellido,
                    dni,
                    contrasena,
                    institucionId,
                    perfil.getOrganizacion().getId(),
                    authentication.getName(),
                    perfil.getRol().name()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Administrador Institucional registrado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/admin-organizacion/administradores-institucionales";
    }

    private PerfilUsuario obtenerPerfilAdministrador(
            Authentication authentication,
            HttpSession session) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object perfilIdObj = session.getAttribute("perfilUsuarioId");

        if (!(perfilIdObj instanceof Long perfilId)) {
            return null;
        }

        Object rolObj = session.getAttribute("rolSeleccionado");

        if (!RolUsuario.ADMINISTRADOR_ORGANIZACION.name().equals(rolObj)) {
            return null;
        }

        PerfilUsuario perfil = perfilRepository
                .findByIdAndIdentidadUsuarioDniAndActivoTrue(
                        perfilId,
                        authentication.getName())
                .orElse(null);

        if (perfil == null
                || perfil.getRol() != RolUsuario.ADMINISTRADOR_ORGANIZACION
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()) {
            return null;
        }

        Object organizacionIdObj = session.getAttribute("organizacionId");

        if (!(organizacionIdObj instanceof Long organizacionId)
                || !perfil.getOrganizacion().getId().equals(organizacionId)) {
            return null;
        }

        return perfil;
    }
}

