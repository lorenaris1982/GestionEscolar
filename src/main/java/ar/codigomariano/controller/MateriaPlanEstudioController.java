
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
import ar.codigomariano.ejemplo1.domain.MateriaPlanEstudio;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.PlanEstudio;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.MateriaRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.MateriaPlanEstudioService;
import ar.codigomariano.service.PlanEstudioService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/planes-estudio")
public class MateriaPlanEstudioController {

    private final PerfilUsuarioRepository perfilRepository;
    private final MateriaRepository materiaRepository;
    private final PlanEstudioService planService;
    private final MateriaPlanEstudioService asociacionService;

    public MateriaPlanEstudioController(
            PerfilUsuarioRepository perfilRepository,
            MateriaRepository materiaRepository,
            PlanEstudioService planService,
            MateriaPlanEstudioService asociacionService) {

        this.perfilRepository = perfilRepository;
        this.materiaRepository = materiaRepository;
        this.planService = planService;
        this.asociacionService = asociacionService;
    }

    // =====================================================
    // LISTAR PLANES PARA ADMINISTRAR SUS MATERIAS
    // =====================================================

    @GetMapping("/materias")
    @Transactional(readOnly = true)
    public String listarPlanes(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        model.addAttribute(
                "planes",
                planService.listarPorInstitucion(
                        perfil.getInstitucion().getId()));

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        return "admin-institucional/planes-materias";
    }

    // =====================================================
    // VER MATERIAS DE UN PLAN
    // =====================================================

    @GetMapping("/{planId}/materias")
    @Transactional(readOnly = true)
    public String listarMateriasDelPlan(
    		@PathVariable("planId") Long planId,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {

            PlanEstudio plan =
                    planService.obtenerPlan(planId, institucionId);

            List<MateriaPlanEstudio> asociaciones =
                    asociacionService.listarPorPlan(
                            planId, institucionId);

            model.addAttribute("plan", plan);
            model.addAttribute("asociaciones", asociaciones);

            return "admin-institucional/materias-del-plan";

        } catch (IllegalArgumentException e) {

            return "redirect:/admin-institucional/planes-estudio/materias";
        }
    }

    // =====================================================
    // FORMULARIO PARA AGREGAR MATERIA
    // =====================================================

    @GetMapping("/{planId}/materias/nueva")
    @Transactional(readOnly = true)
    public String mostrarFormulario(
    		@PathVariable("planId") Long planId,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {

            PlanEstudio plan =
                    planService.obtenerPlan(planId, institucionId);

            if (plan.getEstado().name().equals("BORRADOR") == false) {
                return "redirect:/admin-institucional/planes-estudio/"
                        + planId + "/materias";
            }

            List<Materia> materias =
                    materiaRepository
                            .findByInstitucionIdAndActivaTrue(institucionId);

            model.addAttribute("plan", plan);
            model.addAttribute("materias", materias);

            return "admin-institucional/formulario-materia-plan";

        } catch (IllegalArgumentException e) {

            return "redirect:/admin-institucional/planes-estudio/materias";
        }
    }

    // =====================================================
    // AGREGAR MATERIA AL PLAN
    // =====================================================

    @PostMapping("/{planId}/materias/agregar")
    public String agregarMateria(
    		@PathVariable("planId") Long planId,

            @RequestParam("materiaId")
            Long materiaId,

            @RequestParam(value = "ubicacionCurricular", required = false)
            String ubicacionCurricular,

            @RequestParam(value = "cargaHorariaSemanal", required = false)
            Integer cargaHorariaSemanal,

            @RequestParam(value = "obligatoria", defaultValue = "false")
            boolean obligatoria,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            asociacionService.agregarMateria(
                    planId,
                    materiaId,
                    ubicacionCurricular,
                    cargaHorariaSemanal,
                    obligatoria,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La materia se incorporó correctamente al plan.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/planes-estudio/"
                + planId + "/materias";
    }

    // =====================================================
    // EDITAR ASOCIACIÓN
    // =====================================================

    @PostMapping("/materias/{asociacionId}/editar")
    public String editarAsociacion(
    		@PathVariable("asociacionId") Long asociacionId,

            @RequestParam("planId")
            Long planId,

            @RequestParam(value = "ubicacionCurricular", required = false)
            String ubicacionCurricular,

            @RequestParam(value = "cargaHorariaSemanal", required = false)
            Integer cargaHorariaSemanal,

            @RequestParam(value = "obligatoria", defaultValue = "false")
            boolean obligatoria,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            asociacionService.editarAsociacion(
                    asociacionId,
                    ubicacionCurricular,
                    cargaHorariaSemanal,
                    obligatoria,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La asociación se actualizó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/planes-estudio/"
                + planId + "/materias";
    }

    // =====================================================
    // DESACTIVAR ASOCIACIÓN
    // =====================================================

    @PostMapping("/materias/{asociacionId}/desactivar")
    public String desactivarAsociacion(
    		@PathVariable("asociacionId") Long asociacionId,

            @RequestParam("planId")
            Long planId,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            asociacionService.desactivarAsociacion(
                    asociacionId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La materia se desactivó del plan.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/planes-estudio/"
                + planId + "/materias";
    }

    // =====================================================
    // REACTIVAR ASOCIACIÓN
    // =====================================================

    @PostMapping("/materias/{asociacionId}/reactivar")
    public String reactivarAsociacion(
    		@PathVariable("asociacionId") Long asociacionId,

            @RequestParam("planId")
            Long planId,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            asociacionService.reactivarAsociacion(
                    asociacionId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La materia se reactivó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/planes-estudio/"
                + planId + "/materias";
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
