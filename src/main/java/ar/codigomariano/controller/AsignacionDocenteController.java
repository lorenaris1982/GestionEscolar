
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

import ar.codigomariano.ejemplo1.domain.AsignacionDocente;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionDocente;
import ar.codigomariano.ejemplo1.domain.EstadoPeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.EstadoPlanEstudio;
import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.MateriaPlanEstudio;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.PeriodoLectivo;
import ar.codigomariano.ejemplo1.domain.Profesor;
import ar.codigomariano.ejemplo1.domain.RolUsuario;

import ar.codigomariano.repository.AsignacionDocenteRepository;
import ar.codigomariano.repository.GrupoAcademicoRepository;
import ar.codigomariano.repository.MateriaPlanEstudioRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.PeriodoLectivoRepository;
import ar.codigomariano.repository.ProfesorRepository;

import ar.codigomariano.service.AsignacionDocenteService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/asignaciones-docentes")
public class AsignacionDocenteController {

    private final PerfilUsuarioRepository perfilRepository;
    private final ProfesorRepository profesorRepository;
    private final MateriaPlanEstudioRepository materiaPlanRepository;
    private final GrupoAcademicoRepository grupoRepository;
    private final PeriodoLectivoRepository periodoRepository;
    private final AsignacionDocenteRepository asignacionRepository;
    private final AsignacionDocenteService asignacionService;

    public AsignacionDocenteController(
            PerfilUsuarioRepository perfilRepository,
            ProfesorRepository profesorRepository,
            MateriaPlanEstudioRepository materiaPlanRepository,
            GrupoAcademicoRepository grupoRepository,
            PeriodoLectivoRepository periodoRepository,
            AsignacionDocenteRepository asignacionRepository,
            AsignacionDocenteService asignacionService) {

        this.perfilRepository = perfilRepository;
        this.profesorRepository = profesorRepository;
        this.materiaPlanRepository = materiaPlanRepository;
        this.grupoRepository = grupoRepository;
        this.periodoRepository = periodoRepository;
        this.asignacionRepository = asignacionRepository;
        this.asignacionService = asignacionService;
    }

    // =====================================================
    // LISTAR ASIGNACIONES DOCENTES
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

        List<AsignacionDocente> asignaciones =
                asignacionService.listarPorInstitucion(institucionId);

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute("asignaciones", asignaciones);

        model.addAttribute(
                "estadosAsignacion",
                EstadoAsignacionDocente.values());

        return "admin-institucional/asignaciones-docentes";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE NUEVA ASIGNACIÓN
    // =====================================================

    @GetMapping("/nueva")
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

        // Profesores activos de la institución.

        List<Profesor> profesores =
                profesorRepository
                        .findByPerfilUsuarioInstitucionId(institucionId)
                        .stream()
                        .filter(p -> p.getPerfilUsuario() != null)
                        .filter(p -> p.getPerfilUsuario().isActivo())
                        .filter(p -> p.getPerfilUsuario()
                                .getIdentidadUsuario() != null)
                        .toList();

        // Materias pertenecientes a planes vigentes de la institución.

        List<MateriaPlanEstudio> materiasPlan =
                materiaPlanRepository.findAll()
                        .stream()
                        .filter(MateriaPlanEstudio::isActiva)
                        .filter(mp -> mp.getPlanEstudio() != null)
                        .filter(mp -> mp.getPlanEstudio().getEstado()
                                == EstadoPlanEstudio.VIGENTE)
                        .filter(mp -> mp.getPlanEstudio()
                                .getOfertaEducativa() != null)
                        .filter(mp -> mp.getPlanEstudio()
                                .getOfertaEducativa().getInstitucion() != null)
                        .filter(mp -> institucionId.equals(
                                mp.getPlanEstudio().getOfertaEducativa()
                                        .getInstitucion().getId()))
                        .toList();

        // Grupos activos de la institución.

        List<GrupoAcademico> grupos =
                grupoRepository.findAll()
                        .stream()
                        .filter(GrupoAcademico::isActivo)
                        .filter(g -> g.getOfertaEducativa() != null)
                        .filter(g -> g.getOfertaEducativa()
                                .getInstitucion() != null)
                        .filter(g -> institucionId.equals(
                                g.getOfertaEducativa()
                                        .getInstitucion().getId()))
                        .toList();

        // Períodos planificados o en curso.

        List<PeriodoLectivo> periodos =
                periodoRepository.findAll()
                        .stream()
                        .filter(p -> p.getOfertaEducativa() != null)
                        .filter(p -> p.getOfertaEducativa()
                                .getInstitucion() != null)
                        .filter(p -> institucionId.equals(
                                p.getOfertaEducativa()
                                        .getInstitucion().getId()))
                        .filter(p -> p.getEstado()
                                == EstadoPeriodoLectivo.PLANIFICADO
                                || p.getEstado()
                                == EstadoPeriodoLectivo.EN_CURSO)
                        .toList();

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute("profesores", profesores);
        model.addAttribute("materiasPlan", materiasPlan);
        model.addAttribute("grupos", grupos);
        model.addAttribute("periodos", periodos);

        model.addAttribute("hoy", LocalDate.now());

        return "admin-institucional/formulario-asignacion-docente";
    }

    // =====================================================
    // REGISTRAR ASIGNACIÓN DOCENTE
    // =====================================================

    @PostMapping("/registrar")
    public String registrar(
            @RequestParam("profesorId")
                    Long profesorId,

            @RequestParam("materiaPlanEstudioId")
                    Long materiaPlanEstudioId,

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

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            asignacionService.registrar(
                    profesorId,
                    materiaPlanEstudioId,
                    grupoAcademicoId,
                    periodoLectivoId,
                    fechaInicio,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La asignación docente se registró correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/asignaciones-docentes/nueva";
        }

        return "redirect:/admin-institucional/asignaciones-docentes";
    }

    // =====================================================
    // CAMBIAR ESTADO DE ASIGNACIÓN
    // =====================================================

    @PostMapping("/{asignacionId}/estado")
    public String cambiarEstado(
            @PathVariable("asignacionId")
                    Long asignacionId,

            @RequestParam("nuevoEstado")
                    EstadoAsignacionDocente nuevoEstado,

            @RequestParam(name = "fechaFin", required = false)
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate fechaFin,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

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

        return "redirect:/admin-institucional/asignaciones-docentes";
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
