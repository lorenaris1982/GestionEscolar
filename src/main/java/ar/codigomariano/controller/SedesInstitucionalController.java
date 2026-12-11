
package ar.codigomariano.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.ProvinciaRepository;
import ar.codigomariano.repository.LocalidadRepository;
import ar.codigomariano.service.SedesInstitucionalService;

@Controller
@RequestMapping("/admin-institucional/sedes")
public class SedesInstitucionalController {

    private final PerfilUsuarioRepository perfilRepository;
    private final ProvinciaRepository provinciaRepository;
    private final LocalidadRepository localidadRepository;
    private final SedesInstitucionalService sedesService;

    public SedesInstitucionalController(
            PerfilUsuarioRepository perfilRepository,
            ProvinciaRepository provinciaRepository,
            LocalidadRepository localidadRepository,
            SedesInstitucionalService sedesService) {

        this.perfilRepository = perfilRepository;
        this.provinciaRepository = provinciaRepository;
        this.localidadRepository = localidadRepository;
        this.sedesService = sedesService;
    }

    // =====================================================
    // LISTAR SEDES
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listarSedes(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Institucion institucion = perfil.getInstitucion();
        Long institucionId = institucion.getId();

        model.addAttribute(
                "nombreInstitucion",
                institucion.getNombre());

        model.addAttribute(
                "sedes",
                sedesService.listarSedes(institucionId));

        return "admin-institucional/sedes";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE REGISTRO
    // =====================================================

    @GetMapping("/registrar")
    @Transactional(readOnly = true)
    public String mostrarFormularioRegistro(
            Authentication authentication,
            HttpSession session,
            @RequestParam(name = "provinciaId", required = false)
                    Long provinciaId,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        cargarDatosFormulario(
                model,
                perfil.getInstitucion().getNombre(),
                provinciaId);

        model.addAttribute("modoEdicion", false);

        return "admin-institucional/formulario-sede";
    }

    // =====================================================
    // REGISTRAR SEDE
    // =====================================================

    @PostMapping("/registrar")
    public String registrarSede(
            @RequestParam("nombre") String nombre,
            @RequestParam("localidadId") Long localidadId,
            @RequestParam("direccion") String direccion,
            @RequestParam(name = "telefono", required = false)
                    String telefono,
            @RequestParam(name = "email", required = false)
                    String email,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            sedesService.registrarSede(
                    nombre,
                    localidadId,
                    direccion,
                    telefono,
                    email,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La sede se registró correctamente.");

            return "redirect:/admin-institucional/sedes";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/sedes/registrar";
        }
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE EDICIÓN
    // =====================================================

    @GetMapping("/{sedeId}/editar")
    @Transactional(readOnly = true)
    public String mostrarFormularioEdicion(
            @PathVariable("sedeId") Long sedeId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            Long institucionId = perfil.getInstitucion().getId();

            Sede sede = sedesService.obtenerSede(
                    sedeId, institucionId);

            Long provinciaId = sede.getLocalidad()
                    .getProvincia().getId();

            cargarDatosFormulario(
                    model,
                    perfil.getInstitucion().getNombre(),
                    provinciaId);

            model.addAttribute("sede", sede);
            model.addAttribute("modoEdicion", true);

            return "admin-institucional/formulario-sede";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/sedes";
        }
    }

    // =====================================================
    // GUARDAR EDICIÓN
    // =====================================================

    @PostMapping("/{sedeId}/editar")
    public String editarSede(
            @PathVariable("sedeId") Long sedeId,
            @RequestParam("nombre") String nombre,
            @RequestParam("localidadId") Long localidadId,
            @RequestParam("direccion") String direccion,
            @RequestParam(name = "telefono", required = false)
                    String telefono,
            @RequestParam(name = "email", required = false)
                    String email,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            sedesService.editarSede(
                    sedeId,
                    nombre,
                    localidadId,
                    direccion,
                    telefono,
                    email,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La sede se modificó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/sedes/"
                    + sedeId + "/editar";
        }

        return "redirect:/admin-institucional/sedes";
    }

    // =====================================================
    // DESACTIVAR SEDE
    // =====================================================

    @PostMapping("/{sedeId}/desactivar")
    public String desactivarSede(
            @PathVariable("sedeId") Long sedeId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            sedesService.desactivarSede(
                    sedeId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La sede se desactivó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/sedes";
    }

    // =====================================================
    // REACTIVAR SEDE
    // =====================================================

    @PostMapping("/{sedeId}/reactivar")
    public String reactivarSede(
            @PathVariable("sedeId") Long sedeId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            sedesService.reactivarSede(
                    sedeId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La sede se reactivó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/sedes";
    }

    // =====================================================
    // CARGAR PROVINCIAS Y LOCALIDADES
    // =====================================================

    private void cargarDatosFormulario(
            Model model,
            String nombreInstitucion,
            Long provinciaId) {

        model.addAttribute(
                "nombreInstitucion",
                nombreInstitucion);

        model.addAttribute(
                "provincias",
                provinciaRepository.findAll()
                        .stream()
                        .filter(provincia -> provincia.isActiva())
                        .toList());

        model.addAttribute("provinciaSeleccionada", provinciaId);

        if (provinciaId != null) {

            model.addAttribute(
                    "localidades",
                    localidadRepository.findByProvinciaId(provinciaId)
                            .stream()
                            .filter(localidad -> localidad.isActiva())
                            .toList());

        } else {

            model.addAttribute("localidades", List.of());
        }
    }

    // =====================================================
    // VALIDAR PERFIL DEL ADMINISTRADOR INSTITUCIONAL
    // =====================================================

    private PerfilUsuario obtenerPerfilInstitucional(
            Authentication authentication,
            HttpSession session) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return null;
        }

        Object perfilIdObj =
                session.getAttribute("perfilUsuarioId");

        Object institucionIdObj =
                session.getAttribute("institucionId");

        Object rolObj =
                session.getAttribute("rolSeleccionado");

        if (!(perfilIdObj instanceof Long perfilId)
                || !(institucionIdObj instanceof Long institucionId)
                || !RolUsuario.ADMINISTRADOR_INSTITUCIONAL.name()
                        .equals(rolObj)) {

            return null;
        }

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById(perfilId)
                .orElse(null);

        if (perfil == null
                || !perfil.isActivo()
                || perfil.getIdentidadUsuario() == null
                || !perfil.getIdentidadUsuario().getDni()
                        .equals(authentication.getName())
                || perfil.getRol()
                        != RolUsuario.ADMINISTRADOR_INSTITUCIONAL
                || perfil.getInstitucion() == null
                || !perfil.getInstitucion().isActiva()
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()
                || !perfil.getInstitucion().getId()
                        .equals(institucionId)) {

            return null;
        }

        return perfil;
    }
}
