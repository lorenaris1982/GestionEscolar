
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
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.SedeRepository;
import ar.codigomariano.service.AdministradorSedeService;
import ar.codigomariano.service.InstitucionService;

@Controller
@RequestMapping("/admin-organizacion/administradores-sede")
public class AdministradorSedeController {

    private final PerfilUsuarioRepository perfilRepository;
    private final InstitucionService institucionService;
    private final SedeRepository sedeRepository;
    private final AdministradorSedeService administradorSedeService;

    public AdministradorSedeController(
            PerfilUsuarioRepository perfilRepository,
            InstitucionService institucionService,
            SedeRepository sedeRepository,
            AdministradorSedeService administradorSedeService) {

        this.perfilRepository = perfilRepository;
        this.institucionService = institucionService;
        this.sedeRepository = sedeRepository;
        this.administradorSedeService = administradorSedeService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String mostrarFormulario(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil =
                obtenerPerfilAdministrador(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long organizacionId = perfil.getOrganizacion().getId();

        List<Institucion> instituciones = institucionService
                .listarInstitucionesPorOrganizacion(organizacionId)
                .stream()
                .filter(Institucion::isActiva)
                .toList();

        List<Sede> sedes = instituciones.stream()
                .flatMap(institucion ->
                        sedeRepository.findByInstitucionId(
                                institucion.getId()
                        ).stream()
                )
                .filter(Sede::isActiva)
                .toList();

        model.addAttribute("instituciones", instituciones);
        model.addAttribute("sedes", sedes);

        model.addAttribute(
                "administradores",
                perfilRepository.findByRolAndOrganizacionId(
                        RolUsuario.ADMINISTRADOR_SEDE,
                        organizacionId
                )
        );

        model.addAttribute(
                "nombreOrganizacion",
                perfil.getOrganizacion().getNombre()
        );

        return "admin-organizacion/administradores-sede";
    }

    @PostMapping("/registrar")
    public String registrar(
            @RequestParam("nombre") String nombre,
            @RequestParam("apellido") String apellido,
            @RequestParam("dni") String dni,
            @RequestParam("contrasena") String contrasena,
            @RequestParam("institucionId") Long institucionId,
            @RequestParam("sedeId") Long sedeId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilAdministrador(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            administradorSedeService.registrarAdministradorSede(
                    nombre,
                    apellido,
                    dni,
                    contrasena,
                    institucionId,
                    sedeId,
                    perfil.getOrganizacion().getId(),
                    authentication.getName(),
                    perfil.getRol().name()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Administrador de Sede registrado correctamente."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/admin-organizacion/administradores-sede";
    }
    

    @PostMapping("/{perfilId}/desactivar")
    public String desactivar(
            @org.springframework.web.bind.annotation.PathVariable Long perfilId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilAdministrador(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            administradorSedeService.desactivarAdministradorSede(
                    perfilId,
                    perfil.getOrganizacion().getId(),
                    authentication.getName(),
                    perfil.getRol().name()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Administrador de Sede desactivado correctamente."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/admin-organizacion/administradores-sede";
    }

    @PostMapping("/{perfilId}/reactivar")
    public String reactivar(
            @org.springframework.web.bind.annotation.PathVariable Long perfilId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilAdministrador(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            administradorSedeService.reactivarAdministradorSede(
                    perfilId,
                    perfil.getOrganizacion().getId(),
                    authentication.getName(),
                    perfil.getRol().name()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Administrador de Sede reactivado correctamente."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/admin-organizacion/administradores-sede";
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
                        authentication.getName()
                )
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
