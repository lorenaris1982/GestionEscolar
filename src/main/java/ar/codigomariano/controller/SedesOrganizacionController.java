
package ar.codigomariano.controller;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.LocalidadRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.ProvinciaRepository;
import ar.codigomariano.repository.SedeRepository;
import ar.codigomariano.service.SedeService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-organizacion/sedes")
public class SedesOrganizacionController {

    private final PerfilUsuarioRepository perfilRepository;
    private final InstitucionRepository institucionRepository;
    private final SedeRepository sedeRepository;
    private final ProvinciaRepository provinciaRepository;
    private final LocalidadRepository localidadRepository;
    private final SedeService sedeService;

    public SedesOrganizacionController(
            PerfilUsuarioRepository perfilRepository,
            InstitucionRepository institucionRepository,
            SedeRepository sedeRepository,
            ProvinciaRepository provinciaRepository,
            LocalidadRepository localidadRepository,
            SedeService sedeService) {

        this.perfilRepository = perfilRepository;
        this.institucionRepository = institucionRepository;
        this.sedeRepository = sedeRepository;
        this.provinciaRepository = provinciaRepository;
        this.localidadRepository = localidadRepository;
        this.sedeService = sedeService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String listarSedes(
            Authentication authentication,
            HttpSession session,
            @RequestParam(name = "institucionId", required = false)
            Long institucionId,
            @RequestParam(name = "provinciaId", required = false)
            Long provinciaId,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilOrganizacion(
                authentication, session);

        Long organizacionId = perfil.getOrganizacion().getId();

        List<Institucion> instituciones =
                institucionRepository.findByOrganizacionId(organizacionId)
                        .stream()
                        .filter(Institucion::isActiva)
                        .toList();

        model.addAttribute("organizacion", perfil.getOrganizacion());
        model.addAttribute("instituciones", instituciones);
        model.addAttribute("provincias", provinciaRepository.findAll());
        model.addAttribute("institucionSeleccionada", institucionId);
        model.addAttribute("provinciaSeleccionada", provinciaId);

        if (provinciaId != null) {
            model.addAttribute(
                    "localidades",
                    localidadRepository.findByProvinciaId(provinciaId)
                            .stream()
                            .filter(localidad -> localidad.isActiva())
                            .toList()
            );
        } else {
            model.addAttribute("localidades", List.of());
        }

        if (institucionId != null) {

            Institucion institucion = institucionRepository
                    .findById(institucionId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "La institución no existe."));

            if (institucion.getOrganizacion() == null
                    || !institucion.getOrganizacion().getId()
                            .equals(organizacionId)) {

                throw new AccessDeniedException(
                        "La institución no pertenece a tu organización.");
            }

            model.addAttribute(
                    "sedes",
                    sedeRepository.findByInstitucionId(institucionId)
            );

            model.addAttribute("institucion", institucion);

        } else {
            model.addAttribute("sedes", List.of());
        }

        return "admin-organizacion/sedes";
    }

    @PostMapping("/registrar")
    public String registrarSede(
            Authentication authentication,
            HttpSession session,
            @RequestParam(name = "nombre") String nombre,
            @RequestParam(name = "institucionId") Long institucionId,
            @RequestParam(name = "localidadId") Long localidadId,
            @RequestParam(name = "direccion", required = false) String direccion,
            @RequestParam(name = "telefono", required = false) String telefono,
            @RequestParam(name = "email", required = false) String email,
            RedirectAttributes redirectAttributes) {

        try {
            PerfilUsuario perfil = obtenerPerfilOrganizacion(
                    authentication, session);

            sedeService.registrarSede(
                    nombre,
                    institucionId,
                    localidadId,
                    direccion,
                    telefono,
                    email,
                    perfil.getOrganizacion().getId()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La sede se registró correctamente.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError", e.getMessage());
        }

        return "redirect:/admin-organizacion/sedes?institucionId="
                + institucionId;
    }

    @PostMapping("/{sedeId}/desactivar")
    public String desactivarSede(
            Authentication authentication,
            HttpSession session,
            @PathVariable(name = "sedeId") Long sedeId,
            @RequestParam(name = "institucionId") Long institucionId,
            RedirectAttributes redirectAttributes) {

        try {
            PerfilUsuario perfil = obtenerPerfilOrganizacion(
                    authentication, session);

            sedeService.desactivarSede(
                    sedeId,
                    perfil.getOrganizacion().getId()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La sede se desactivó correctamente.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError", e.getMessage());
        }

        return "redirect:/admin-organizacion/sedes?institucionId="
                + institucionId;
    }

    @PostMapping("/{sedeId}/reactivar")
    public String reactivarSede(
            Authentication authentication,
            HttpSession session,
            @PathVariable(name = "sedeId") Long sedeId,
            @RequestParam(name = "institucionId") Long institucionId,
            RedirectAttributes redirectAttributes) {

        try {
            PerfilUsuario perfil = obtenerPerfilOrganizacion(
                    authentication, session);

            sedeService.reactivarSede(
                    sedeId,
                    perfil.getOrganizacion().getId()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La sede se reactivó correctamente.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError", e.getMessage());
        }

        return "redirect:/admin-organizacion/sedes?institucionId="
                + institucionId;
    }

    private PerfilUsuario obtenerPerfilOrganizacion(
            Authentication authentication,
            HttpSession session) {

        if (authentication == null) {
            throw new AccessDeniedException("Acceso no autorizado.");
        }

        Object perfilId = session.getAttribute("perfilUsuarioId");
        Object organizacionId = session.getAttribute("organizacionId");

        if (!(perfilId instanceof Long)
                || !(organizacionId instanceof Long)
                || !"ADMINISTRADOR_ORGANIZACION".equals(
                        session.getAttribute("rolSeleccionado"))) {

            throw new AccessDeniedException(
                    "No hay un perfil de organización válido seleccionado.");
        }

        PerfilUsuario perfil = perfilRepository
                .findByIdAndIdentidadUsuarioDniAndActivoTrue(
                        (Long) perfilId,
                        authentication.getName())
                .orElseThrow(() -> new AccessDeniedException(
                        "El perfil no está autorizado."));

        if (perfil.getRol() == null
                || !perfil.getRol().name().equals(
                        "ADMINISTRADOR_ORGANIZACION")
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()
                || !perfil.getOrganizacion().getId()
                        .equals((Long) organizacionId)) {

            throw new AccessDeniedException(
                    "No tenés permisos para consultar esta organización.");
        }

        return perfil;
    }
}
