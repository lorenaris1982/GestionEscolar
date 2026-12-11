
package ar.codigomariano.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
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

import ar.codigomariano.ejemplo1.domain.EstadoAsignacionPreceptor;
import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;

import ar.codigomariano.repository.GrupoAcademicoRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;

import ar.codigomariano.service.AsignacionPreceptorService;
import ar.codigomariano.service.OfertaEducativaService;
import ar.codigomariano.service.PeriodoLectivoService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/asignaciones-preceptor")
public class AsignacionPreceptorController {

    private final PerfilUsuarioRepository perfilRepository;
    private final GrupoAcademicoRepository grupoRepository;
    private final AsignacionPreceptorService asignacionService;
    private final OfertaEducativaService ofertaService;
    private final PeriodoLectivoService periodoService;

    public AsignacionPreceptorController(
            PerfilUsuarioRepository perfilRepository,
            GrupoAcademicoRepository grupoRepository,
            AsignacionPreceptorService asignacionService,
            OfertaEducativaService ofertaService,
            PeriodoLectivoService periodoService) {

        this.perfilRepository = perfilRepository;
        this.grupoRepository = grupoRepository;
        this.asignacionService = asignacionService;
        this.ofertaService = ofertaService;
        this.periodoService = periodoService;
    }

    // =====================================================
    // LISTAR ASIGNACIONES
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listarAsignaciones(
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
                "asignaciones",
                asignacionService.listarPorInstitucion(institucionId));

        model.addAttribute(
                "estadosAsignacion",
                EstadoAsignacionPreceptor.values());

        return "admin-institucional/asignaciones-preceptor";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE ASIGNACIÓN
    // =====================================================

    @GetMapping("/nueva")
    @Transactional(readOnly = true)
    public String mostrarFormulario(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        List<PerfilUsuario> preceptores = perfilRepository
                .findByRolAndInstitucionIdAndActivoTrue(
                        RolUsuario.PRECEPTOR,
                        institucionId);

        List<OfertaEducativa> ofertas = ofertaService
                .listarPorInstitucion(institucionId)
                .stream()
                .filter(OfertaEducativa::isActiva)
                .toList();

        List<GrupoAcademico> grupos = ofertas.stream()
                .flatMap(oferta ->
                        grupoRepository
                                .findByOfertaEducativaIdAndActivoTrue(
                                        oferta.getId())
                                .stream())
                .toList();

        model.addAttribute("preceptores", preceptores);
        model.addAttribute("grupos", grupos);

        model.addAttribute(
                "periodos",
                periodoService.listarPorInstitucion(institucionId)
                        .stream()
                        .filter(periodo ->
                                periodo.getEstado()
                                        != ar.codigomariano.ejemplo1.domain.EstadoPeriodoLectivo.CANCELADO)
                        .filter(periodo ->
                                periodo.getEstado()
                                        != ar.codigomariano.ejemplo1.domain.EstadoPeriodoLectivo.FINALIZADO)
                        .toList());

        model.addAttribute(
                "fechaActual",
                LocalDate.now());

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        return "admin-institucional/formulario-asignacion-preceptor";
    }

    // =====================================================
    // REGISTRAR ASIGNACIÓN
    // =====================================================

    @PostMapping("/registrar")
    public String registrarAsignacion(
            @RequestParam("perfilUsuarioId")
                    Long perfilUsuarioId,

            @RequestParam("grupoAcademicoId")
                    Long grupoAcademicoId,

            @RequestParam("periodoLectivoId")
                    Long periodoLectivoId,

            @RequestParam("fechaInicio")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate fechaInicio,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            asignacionService.asignarPreceptor(
                    perfilUsuarioId,
                    grupoAcademicoId,
                    periodoLectivoId,
                    fechaInicio,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La asignación del preceptor se registró correctamente.");

            return "redirect:/admin-institucional/asignaciones-preceptor";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/asignaciones-preceptor/nueva";
        }
    }

    // =====================================================
    // CAMBIAR ESTADO DE ASIGNACIÓN
    // =====================================================

    @PostMapping("/{asignacionId}/estado")
    public String cambiarEstado(
            @PathVariable("asignacionId")
                    Long asignacionId,

            @RequestParam("nuevoEstado")
                    EstadoAsignacionPreceptor nuevoEstado,

            @RequestParam(name = "fechaFin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate fechaFin,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            asignacionService.cambiarEstado(
                    asignacionId,
                    nuevoEstado,
                    fechaFin,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El estado de la asignación se actualizó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/asignaciones-preceptor";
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
