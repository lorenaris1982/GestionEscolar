
package ar.codigomariano.controller;

import java.time.LocalDate;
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

import ar.codigomariano.ejemplo1.domain.EstadoInscripcion;
import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.Inscripcion;
import ar.codigomariano.ejemplo1.domain.MateriaPlanEstudio;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;

import ar.codigomariano.repository.GrupoAcademicoRepository;
import ar.codigomariano.repository.MateriaPlanEstudioRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;

import ar.codigomariano.service.CursadaService;
import ar.codigomariano.service.InscripcionService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/cursadas")
public class CursadaController {

    private final PerfilUsuarioRepository perfilRepository;
    private final InscripcionService inscripcionService;
    private final CursadaService cursadaService;
    private final MateriaPlanEstudioRepository materiaPlanRepository;
    private final GrupoAcademicoRepository grupoRepository;

    public CursadaController(
            PerfilUsuarioRepository perfilRepository,
            InscripcionService inscripcionService,
            CursadaService cursadaService,
            MateriaPlanEstudioRepository materiaPlanRepository,
            GrupoAcademicoRepository grupoRepository) {

        this.perfilRepository = perfilRepository;
        this.inscripcionService = inscripcionService;
        this.cursadaService = cursadaService;
        this.materiaPlanRepository = materiaPlanRepository;
        this.grupoRepository = grupoRepository;
    }

    // =====================================================
    // LISTAR CURSADAS
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listarCursadas(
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
                "cursadas",
                cursadaService.listarPorInstitucion(institucionId));

        return "admin-institucional/cursadas";
    }

    // =====================================================
    // MOSTRAR INSCRIPCIONES ACTIVAS
    // =====================================================

    @GetMapping("/nueva")
    @Transactional(readOnly = true)
    public String mostrarInscripcionesActivas(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        List<Inscripcion> inscripciones = inscripcionService
                .listarPorInstitucion(institucionId)
                .stream()
                .filter(inscripcion ->
                        inscripcion.getEstado()
                                == EstadoInscripcion.ACTIVA)
                .filter(inscripcion ->
                        inscripcion.getPlanEstudio() != null)
                .toList();

        model.addAttribute("inscripciones", inscripciones);

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        return "admin-institucional/seleccionar-inscripcion-cursada";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE CURSADA
    // =====================================================

    @GetMapping("/nueva/{inscripcionId}")
    @Transactional(readOnly = true)
    public String mostrarFormularioCursada(
            @PathVariable("inscripcionId") Long inscripcionId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {

            Inscripcion inscripcion = inscripcionService
                    .obtenerInscripcion(inscripcionId, institucionId);

            if (inscripcion.getEstado()
                    != EstadoInscripcion.ACTIVA) {

                throw new IllegalArgumentException(
                        "Solo se pueden registrar cursadas para inscripciones activas.");
            }

            if (inscripcion.getPlanEstudio() == null) {
                throw new IllegalArgumentException(
                        "La inscripción no tiene un plan de estudios asignado.");
            }

            List<MateriaPlanEstudio> materias =
                    materiaPlanRepository
                            .findByPlanEstudioIdAndActivaTrue(
                                    inscripcion.getPlanEstudio().getId())
                            .stream()
                            .filter(materiaPlan ->
                                    materiaPlan.getMateria().isActiva())
                            .toList();

            List<GrupoAcademico> grupos =
                    grupoRepository
                            .findByOfertaEducativaIdAndActivoTrue(
                                    inscripcion.getOfertaEducativa().getId());

            model.addAttribute("inscripcion", inscripcion);
            model.addAttribute("materias", materias);
            model.addAttribute("grupos", grupos);

            model.addAttribute(
                    "fechaMinima",
                    inscripcion.getFechaIngreso() != null
                            ? inscripcion.getFechaIngreso()
                            : inscripcion.getPeriodoLectivo().getFechaInicio());

            model.addAttribute(
                    "fechaMaxima",
                    inscripcion.getPeriodoLectivo().getFechaFin());

            model.addAttribute(
                    "fechaActual",
                    LocalDate.now());

            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre());

            return "admin-institucional/formulario-cursada";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/cursadas/nueva";
        }
    }

    // =====================================================
    // REGISTRAR CURSADA
    // =====================================================

    @PostMapping("/registrar")
    public String registrarCursada(
            @RequestParam("inscripcionId") Long inscripcionId,
            @RequestParam("materiaPlanEstudioId")
                    Long materiaPlanEstudioId,
            @RequestParam("grupoAcademicoId")
                    Long grupoAcademicoId,
            @RequestParam("fechaInicio")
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

            cursadaService.registrarCursada(
                    inscripcionId,
                    materiaPlanEstudioId,
                    grupoAcademicoId,
                    fechaInicio,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La cursada se registró correctamente. Estado: PENDIENTE.");

            return "redirect:/admin-institucional/cursadas";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/cursadas/nueva/"
                    + inscripcionId;
        }
    }

    // =====================================================
    // VER DETALLE DE CURSADA
    // =====================================================

    @GetMapping("/{cursadaId}")
    @Transactional(readOnly = true)
    public String verDetalleCursada(
            @PathVariable("cursadaId") Long cursadaId,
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

            model.addAttribute(
                    "cursada",
                    cursadaService.obtenerCursada(
                            cursadaId,
                            perfil.getInstitucion().getId()));

            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre());

            return "admin-institucional/detalle-cursada";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/cursadas";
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
