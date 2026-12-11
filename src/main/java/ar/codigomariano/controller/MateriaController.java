
package ar.codigomariano.controller;

import java.util.List;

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

import ar.codigomariano.ejemplo1.domain.Materia;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.MateriaService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/materias")
public class MateriaController {

    private final PerfilUsuarioRepository perfilRepository;
    private final MateriaService materiaService;

    public MateriaController(
            PerfilUsuarioRepository perfilRepository,
            MateriaService materiaService) {

        this.perfilRepository = perfilRepository;
        this.materiaService = materiaService;
    }

    // =====================================================
    // LISTAR MATERIAS
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listar(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        List<Materia> materias =
                materiaService.listarMaterias(institucionId);

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute("materias", materias);

        return "admin-institucional/materias";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE REGISTRO
    // =====================================================

    @GetMapping("/nueva")
    public String mostrarFormularioRegistro(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        return "admin-institucional/formulario-materia";
    }

    // =====================================================
    // REGISTRAR MATERIA
    // =====================================================

    @PostMapping("/registrar")
    public String registrar(
            @RequestParam(value = "codigo", required = false)
                    String codigo,

            @RequestParam("nombre")
                    String nombre,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            materiaService.registrarMateria(
                    codigo,
                    nombre,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La materia se registró correctamente.");

            return "redirect:/admin-institucional/materias";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/materias/nueva";
        }
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE EDICIÓN
    // =====================================================

    @GetMapping("/{materiaId}/editar")
    @Transactional(readOnly = true)
    public String mostrarFormularioEdicion(
            @PathVariable("materiaId") Long materiaId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            Materia materia = materiaService.obtenerMateria(
                    materiaId,
                    perfil.getInstitucion().getId());

            model.addAttribute("materia", materia);

            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre());

            return "admin-institucional/formulario-editar-materia";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/materias";
        }
    }

    // =====================================================
    // EDITAR MATERIA
    // =====================================================

    @PostMapping("/{materiaId}/editar")
    public String editar(
            @PathVariable("materiaId") Long materiaId,

            @RequestParam(value = "codigo", required = false)
                    String codigo,

            @RequestParam("nombre")
                    String nombre,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            materiaService.editarMateria(
                    materiaId,
                    codigo,
                    nombre,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La materia se actualizó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/materias/"
                    + materiaId + "/editar";
        }

        return "redirect:/admin-institucional/materias";
    }

    // =====================================================
    // DESACTIVAR MATERIA
    // =====================================================

    @PostMapping("/{materiaId}/desactivar")
    public String desactivar(
            @PathVariable("materiaId") Long materiaId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            materiaService.desactivarMateria(
                    materiaId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La materia se desactivó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/materias";
    }

    // =====================================================
    // REACTIVAR MATERIA
    // =====================================================

    @PostMapping("/{materiaId}/reactivar")
    public String reactivar(
            @PathVariable("materiaId") Long materiaId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            materiaService.reactivarMateria(
                    materiaId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La materia se reactivó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/materias";
    }

    // =====================================================
    // VALIDAR PERFIL INSTITUCIONAL ACTIVO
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

        PerfilUsuario perfil =
                perfilRepository.findWithAmbitosById(perfilId)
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
