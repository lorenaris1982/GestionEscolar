
package ar.codigomariano.controller;

import java.time.LocalDate;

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

import ar.codigomariano.ejemplo1.domain.EstadoPeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.TipoPeriodoLectivo;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.OfertaEducativaRepository;
import ar.codigomariano.service.OfertaEducativaService;
import ar.codigomariano.service.PeriodoLectivoService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/periodos-lectivos")
public class PeriodoLectivoController {

    private final PerfilUsuarioRepository perfilRepository;
    private final OfertaEducativaRepository ofertaRepository;
    private final OfertaEducativaService ofertaService;
    private final PeriodoLectivoService periodoService;

    public PeriodoLectivoController(
            PerfilUsuarioRepository perfilRepository,
            OfertaEducativaRepository ofertaRepository,
            OfertaEducativaService ofertaService,
            PeriodoLectivoService periodoService) {

        this.perfilRepository = perfilRepository;
        this.ofertaRepository = ofertaRepository;
        this.ofertaService = ofertaService;
        this.periodoService = periodoService;
    }

    // =====================================================
    // LISTAR PERÍODOS LECTIVOS
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listarPeriodos(
            @RequestParam(name = "ofertaId", required = false)
                    Long ofertaId,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute(
                "ofertas",
                ofertaService.listarPorInstitucion(institucionId));

        if (ofertaId != null) {
            try {
                model.addAttribute(
                        "periodos",
                        periodoService.listarPorOferta(
                                ofertaId, institucionId));

                model.addAttribute("ofertaSeleccionada", ofertaId);

            } catch (IllegalArgumentException e) {
                model.addAttribute("mensajeError", e.getMessage());
                model.addAttribute(
                        "periodos",
                        periodoService.listarPorInstitucion(institucionId));
            }
        } else {
            model.addAttribute(
                    "periodos",
                    periodoService.listarPorInstitucion(institucionId));
        }

        return "admin-institucional/periodos-lectivos";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE REGISTRO
    // =====================================================

    @GetMapping("/registrar")
    @Transactional(readOnly = true)
    public String mostrarFormularioRegistro(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute(
                "ofertas",
                ofertaService.listarPorInstitucion(institucionId));

        model.addAttribute(
                "tiposPeriodo",
                TipoPeriodoLectivo.values());

        return "admin-institucional/formulario-periodo-lectivo";
    }

    // =====================================================
    // REGISTRAR PERÍODO LECTIVO
    // =====================================================

    @PostMapping("/registrar")
    public String registrarPeriodo(
            @RequestParam("nombre") String nombre,
            @RequestParam("fechaInicio") LocalDate fechaInicio,
            @RequestParam("fechaFin") LocalDate fechaFin,
            @RequestParam("tipoPeriodo") TipoPeriodoLectivo tipoPeriodo,
            @RequestParam("ofertaEducativaId") Long ofertaEducativaId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            periodoService.registrarPeriodo(
                    nombre,
                    fechaInicio,
                    fechaFin,
                    tipoPeriodo,
                    ofertaEducativaId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El período lectivo se registró correctamente.");

            return "redirect:/admin-institucional/periodos-lectivos";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/periodos-lectivos/registrar";
        }
    }

    // =====================================================
    // CAMBIAR ESTADO DEL PERÍODO
    // =====================================================

    @PostMapping("/{periodoId}/estado")
    public String cambiarEstado(
            @PathVariable("periodoId") Long periodoId,
            @RequestParam("nuevoEstado")
                    EstadoPeriodoLectivo nuevoEstado,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            periodoService.cambiarEstado(
                    periodoId,
                    nuevoEstado,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El estado del período lectivo se actualizó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/periodos-lectivos";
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
