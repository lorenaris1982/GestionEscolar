
package ar.codigomariano.controller;

import java.time.LocalDate;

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

import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.ejemplo1.domain.EstadoInscripcion;
import ar.codigomariano.ejemplo1.domain.Inscripcion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;

import ar.codigomariano.repository.PerfilUsuarioRepository;

import ar.codigomariano.service.AlumnoService;
import ar.codigomariano.service.InscripcionService;
import ar.codigomariano.service.OfertaEducativaService;
import ar.codigomariano.service.PeriodoLectivoService;
import ar.codigomariano.service.PlanEstudioService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/inscripciones")
public class InscripcionController {

    private final PerfilUsuarioRepository perfilRepository;
    private final AlumnoService alumnoService;
    private final InscripcionService inscripcionService;
    private final OfertaEducativaService ofertaService;
    private final PeriodoLectivoService periodoService;
    private final PlanEstudioService planService;

    public InscripcionController(
            PerfilUsuarioRepository perfilRepository,
            AlumnoService alumnoService,
            InscripcionService inscripcionService,
            OfertaEducativaService ofertaService,
            PeriodoLectivoService periodoService,
            PlanEstudioService planService) {

        this.perfilRepository = perfilRepository;
        this.alumnoService = alumnoService;
        this.inscripcionService = inscripcionService;
        this.ofertaService = ofertaService;
        this.periodoService = periodoService;
        this.planService = planService;
    }

    // =====================================================
    // LISTAR INSCRIPCIONES
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listarInscripciones(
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
                "inscripciones",
                inscripcionService.listarPorInstitucion(institucionId));

        model.addAttribute(
                "estadosInscripcion",
                EstadoInscripcion.values());

        return "admin-institucional/inscripciones";
    }
    
 // =====================================================
 // MOSTRAR PANTALLA PARA BUSCAR ALUMNO
 // =====================================================

 @GetMapping("/nueva")
 @Transactional(readOnly = true)
 public String mostrarBusquedaAlumno(
         Authentication authentication,
         HttpSession session,
         Model model) {

     PerfilUsuario perfil = obtenerPerfilInstitucional(
             authentication, session);

     if (perfil == null) {
         return "redirect:/acceso-denegado";
     }

     model.addAttribute(
             "nombreInstitucion",
             perfil.getInstitucion().getNombre());

     model.addAttribute(
             "nombreAdministrador",
             perfil.getIdentidadUsuario().getNombre()
                     + " "
                     + perfil.getIdentidadUsuario().getApellido());

     return "admin-institucional/buscar-alumno-inscripcion";
 }

    // =====================================================
    // BUSCAR ALUMNO POR DNI
    // =====================================================

    @PostMapping("/buscar-alumno")
    @Transactional(readOnly = true)
    public String buscarAlumno(
            @RequestParam("dni") String dni,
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

            Alumno alumno = alumnoService.buscarPorDniEInstitucion(
                    dni,
                    perfil.getInstitucion().getId());

            model.addAttribute("alumno", alumno);

            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre());

            return cargarFormularioInscripcion(
                    alumno,
                    perfil,
                    model);

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/inscripciones";
        }
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE INSCRIPCIÓN
    // =====================================================

    @GetMapping("/registrar/{alumnoId}")
    @Transactional(readOnly = true)
    public String mostrarFormularioInscripcion(
            @PathVariable("alumnoId") Long alumnoId,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            Alumno alumno = alumnoService.buscarPorDniEInstitucion(
                    obtenerDniAlumno(alumnoId, perfil),
                    perfil.getInstitucion().getId());

            return cargarFormularioInscripcion(
                    alumno,
                    perfil,
                    model);

        } catch (IllegalArgumentException e) {

            return "redirect:/admin-institucional/inscripciones";
        }
    }

    // =====================================================
    // REGISTRAR INSCRIPCIÓN
    // =====================================================

    @PostMapping("/registrar")
    public String registrarInscripcion(
            @RequestParam("alumnoId") Long alumnoId,
            @RequestParam("ofertaEducativaId") Long ofertaEducativaId,
            @RequestParam(name = "planEstudioId", required = false)
                    Long planEstudioId,
            @RequestParam("periodoLectivoId") Long periodoLectivoId,
            @RequestParam("fechaInscripcion") LocalDate fechaInscripcion,
            @RequestParam(name = "observaciones", required = false)
                    String observaciones,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            Inscripcion inscripcion =
                    inscripcionService.registrarInscripcion(
                            alumnoId,
                            ofertaEducativaId,
                            planEstudioId,
                            periodoLectivoId,
                            fechaInscripcion,
                            observaciones,
                            perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La inscripción se registró correctamente. Estado: PENDIENTE.");

            return "redirect:/admin-institucional/inscripciones";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/inscripciones";
        }
    }

    // =====================================================
    // CAMBIAR ESTADO DE INSCRIPCIÓN
    // =====================================================

    @PostMapping("/{inscripcionId}/estado")
    public String cambiarEstado(
            @PathVariable("inscripcionId") Long inscripcionId,
            @RequestParam("nuevoEstado")
                    EstadoInscripcion nuevoEstado,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            inscripcionService.cambiarEstado(
                    inscripcionId,
                    nuevoEstado,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El estado de la inscripción se actualizó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/inscripciones";
    }

    // =====================================================
    // CARGAR DATOS DEL FORMULARIO
    // =====================================================

    private String cargarFormularioInscripcion(
            Alumno alumno,
            PerfilUsuario perfil,
            Model model) {

        Long institucionId = perfil.getInstitucion().getId();

        model.addAttribute("alumno", alumno);

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute(
                "ofertas",
                ofertaService.listarPorInstitucion(institucionId));

        model.addAttribute(
                "periodos",
                periodoService.listarPorInstitucion(institucionId));

        model.addAttribute(
                "planes",
                planService.listarPorInstitucion(institucionId));

        model.addAttribute(
                "fechaActual",
                LocalDate.now());

        return "admin-institucional/formulario-inscripcion";
    }

    // =====================================================
    // OBTENER DNI DEL ALUMNO DENTRO DE LA INSTITUCIÓN
    // =====================================================

    private String obtenerDniAlumno(
            Long alumnoId,
            PerfilUsuario perfil) {

        Alumno alumno = alumnoService.buscarPorIdEInstitucion(
                alumnoId,
                perfil.getInstitucion().getId());

        return alumno.getPerfilUsuario()
                .getIdentidadUsuario()
                .getDni();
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
