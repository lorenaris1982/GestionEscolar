
package ar.codigomariano.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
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

import jakarta.servlet.http.HttpSession;

import ar.codigomariano.ejemplo1.domain.AsignacionDocente;
import ar.codigomariano.ejemplo1.domain.ConfiguracionEvaluacion;
import ar.codigomariano.ejemplo1.domain.EscalaCalificacion;
import ar.codigomariano.ejemplo1.domain.EstadoAsignacionDocente;
import ar.codigomariano.ejemplo1.domain.EstadoEvaluacion;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.TipoEvaluacion;

import ar.codigomariano.repository.AsignacionDocenteRepository;
import ar.codigomariano.repository.ConfiguracionEvaluacionRepository;
import ar.codigomariano.repository.EscalaCalificacionRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;

import ar.codigomariano.service.EvaluacionService;

@Controller
@RequestMapping("/admin-institucional/evaluaciones")
public class EvaluacionController {

    private final PerfilUsuarioRepository perfilRepository;
    private final AsignacionDocenteRepository asignacionRepository;
    private final ConfiguracionEvaluacionRepository configuracionRepository;
    private final EscalaCalificacionRepository escalaRepository;
    private final EvaluacionService evaluacionService;

    public EvaluacionController(
            PerfilUsuarioRepository perfilRepository,
            AsignacionDocenteRepository asignacionRepository,
            ConfiguracionEvaluacionRepository configuracionRepository,
            EscalaCalificacionRepository escalaRepository,
            EvaluacionService evaluacionService) {

        this.perfilRepository = perfilRepository;
        this.asignacionRepository = asignacionRepository;
        this.configuracionRepository = configuracionRepository;
        this.escalaRepository = escalaRepository;
        this.evaluacionService = evaluacionService;
    }

    // =====================================================
    // LISTAR EVALUACIONES
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listarEvaluaciones(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute(
                "evaluaciones",
                evaluacionService.listarPorInstitucion(institucionId));

        model.addAttribute(
                "estadosEvaluacion",
                EstadoEvaluacion.values());

        return "admin-institucional/evaluaciones";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE NUEVA EVALUACIÓN
    // =====================================================

    @GetMapping("/nueva")
    @Transactional(readOnly = true)
    public String mostrarFormularioNuevaEvaluacion(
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
                asignacionRepository
                        .findByProfesorPerfilUsuarioInstitucionId(
                                institucionId)
                        .stream()
                        .filter(a -> a.getEstado()
                                == EstadoAsignacionDocente.ACTIVA)
                        .toList();

        List<ConfiguracionEvaluacion> configuraciones =
                configuracionRepository
                        .findByInstitucionIdAndActivaTrue(institucionId);

        List<EscalaCalificacion> escalas =
                new ArrayList<>();

        for (ConfiguracionEvaluacion configuracion : configuraciones) {

            escalas.addAll(
                    escalaRepository
                            .findByConfiguracionEvaluacionIdAndActivaTrue(
                                    configuracion.getId()));
        }

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute("asignaciones", asignaciones);
        model.addAttribute("escalas", escalas);

        model.addAttribute(
                "tiposEvaluacion",
                TipoEvaluacion.values());

        model.addAttribute("hoy", LocalDate.now());

        return "admin-institucional/formulario-evaluacion";
    }

    // =====================================================
    // REGISTRAR EVALUACIÓN
    // =====================================================

    @PostMapping("/registrar")
    public String registrarEvaluacion(

            @RequestParam("asignacionDocenteId")
                    Long asignacionDocenteId,

            @RequestParam("escalaCalificacionId")
                    Long escalaCalificacionId,

            @RequestParam("nombre")
                    String nombre,

            @RequestParam(name = "descripcion", required = false)
                    String descripcion,

            @RequestParam("tipoEvaluacion")
                    TipoEvaluacion tipoEvaluacion,

            @RequestParam("fechaEvaluacion")
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate fechaEvaluacion,

            @RequestParam(name = "puntajeMaximo", required = false)
                    BigDecimal puntajeMaximo,

            @RequestParam(name = "ponderacion", required = false)
                    BigDecimal ponderacion,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            evaluacionService.crearEvaluacion(
                    asignacionDocenteId,
                    escalaCalificacionId,
                    nombre,
                    descripcion,
                    tipoEvaluacion,
                    fechaEvaluacion,
                    puntajeMaximo,
                    ponderacion,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La evaluación se registró correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/evaluaciones/nueva";
        }

        return "redirect:/admin-institucional/evaluaciones";
    }

    // =====================================================
    // CAMBIAR ESTADO DE UNA EVALUACIÓN
    // =====================================================

    @PostMapping("/{evaluacionId}/estado")
    public String cambiarEstado(

            @PathVariable("evaluacionId")
                    Long evaluacionId,

            @RequestParam("nuevoEstado")
                    EstadoEvaluacion nuevoEstado,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            evaluacionService.cambiarEstado(
                    evaluacionId,
                    nuevoEstado,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El estado de la evaluación se actualizó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/evaluaciones";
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
