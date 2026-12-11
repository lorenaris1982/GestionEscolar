
package ar.codigomariano.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.codigomariano.ejemplo1.domain.EstadoPlanEstudio;
import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.PlanEstudio;
import ar.codigomariano.ejemplo1.domain.RolUsuario;

import ar.codigomariano.repository.OfertaEducativaRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;

import ar.codigomariano.service.PlanEstudioService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/planes-estudio")
public class PlanEstudioController {

    private final PerfilUsuarioRepository perfilRepository;
    private final OfertaEducativaRepository ofertaRepository;
    private final PlanEstudioService planService;

    public PlanEstudioController(
            PerfilUsuarioRepository perfilRepository,
            OfertaEducativaRepository ofertaRepository,
            PlanEstudioService planService) {

        this.perfilRepository = perfilRepository;
        this.ofertaRepository = ofertaRepository;
        this.planService = planService;
    }

    // =====================================================
    // LISTAR PLANES DE ESTUDIO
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

        List<PlanEstudio> planes =
                planService.listarPorInstitucion(institucionId);

        model.addAttribute("planes", planes);

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute(
                "estadosPlan",
                EstadoPlanEstudio.values());

        return "admin-institucional/planes-estudio";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE REGISTRO
    // =====================================================

    @GetMapping("/nuevo")
    @Transactional(readOnly = true)
    public String mostrarFormulario(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        List<OfertaEducativa> ofertas =
                ofertaRepository.findByInstitucionIdAndActivaTrue(
                        institucionId);

        model.addAttribute("ofertas", ofertas);

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute("hoy", LocalDate.now());

        return "admin-institucional/formulario-plan-estudio";
    }

    // =====================================================
    // REGISTRAR PLAN DE ESTUDIO
    // =====================================================

    @PostMapping("/registrar")
    public String registrar(
            @RequestParam("nombre")
                    String nombre,

            @RequestParam(value = "codigo", required = false)
                    String codigo,

            @RequestParam("version")
                    Integer version,

            @RequestParam(value = "fechaVigenciaDesde", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate fechaVigenciaDesde,

            @RequestParam(value = "fechaVigenciaHasta", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate fechaVigenciaHasta,

            @RequestParam(value = "descripcion", required = false)
                    String descripcion,

            @RequestParam("ofertaEducativaId")
                    Long ofertaEducativaId,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            planService.registrarPlan(
                    nombre,
                    codigo,
                    version,
                    fechaVigenciaDesde,
                    fechaVigenciaHasta,
                    descripcion,
                    ofertaEducativaId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El plan de estudios se registró correctamente.");

            return "redirect:/admin-institucional/planes-estudio";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/planes-estudio/nuevo";
        }
    }

    // =====================================================
    // CAMBIAR ESTADO DEL PLAN
    // =====================================================

    @PostMapping("/{planId}/estado")
    public String cambiarEstado(
            @PathVariable("planId")
                    Long planId,

            @RequestParam("nuevoEstado")
                    EstadoPlanEstudio nuevoEstado,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            planService.cambiarEstado(
                    planId,
                    nuevoEstado,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El estado del plan se actualizó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/planes-estudio";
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
