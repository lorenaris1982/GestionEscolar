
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

import ar.codigomariano.ejemplo1.domain.EstadoIntegracionGrupo;
import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.Inscripcion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;

import ar.codigomariano.repository.GrupoAcademicoRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;

import ar.codigomariano.service.InscripcionService;
import ar.codigomariano.service.IntegracionGrupoAcademicoService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/integraciones-grupos")
public class IntegracionGrupoAcademicoController {

    private final PerfilUsuarioRepository perfilRepository;
    private final GrupoAcademicoRepository grupoRepository;
    private final InscripcionService inscripcionService;
    private final IntegracionGrupoAcademicoService integracionService;

    public IntegracionGrupoAcademicoController(
            PerfilUsuarioRepository perfilRepository,
            GrupoAcademicoRepository grupoRepository,
            InscripcionService inscripcionService,
            IntegracionGrupoAcademicoService integracionService) {

        this.perfilRepository = perfilRepository;
        this.grupoRepository = grupoRepository;
        this.inscripcionService = inscripcionService;
        this.integracionService = integracionService;
    }

    // =====================================================
    // LISTAR INSCRIPCIONES DE LA INSTITUCIÓN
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

        List<Inscripcion> inscripciones =
                inscripcionService.listarPorInstitucion(institucionId);

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute("inscripciones", inscripciones);

        return "admin-institucional/integraciones-grupos";
    }

    // =====================================================
    // VER INTEGRACIONES DE UNA INSCRIPCIÓN
    // =====================================================

    @GetMapping("/inscripcion/{inscripcionId}")
    @Transactional(readOnly = true)
    public String verIntegraciones(
            @PathVariable("inscripcionId") Long inscripcionId,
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

            Inscripcion inscripcion =
                    inscripcionService.obtenerInscripcion(
                            inscripcionId,
                            institucionId);

            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre());

            model.addAttribute("inscripcion", inscripcion);

            model.addAttribute(
                    "integraciones",
                    integracionService.listarPorInscripcion(
                            inscripcionId,
                            institucionId));
            
            model.addAttribute("fechaActual", LocalDate.now());

            model.addAttribute(
                    "estadosIntegracion",
                    EstadoIntegracionGrupo.values());

            return "admin-institucional/detalle-integraciones-grupo";

        } catch (IllegalArgumentException e) {

            return "redirect:/admin-institucional/integraciones-grupos";
        }
    }

    // =====================================================
    // MOSTRAR FORMULARIO PARA INTEGRAR AL ALUMNO
    // =====================================================

    @GetMapping("/inscripcion/{inscripcionId}/nueva")
    @Transactional(readOnly = true)
    public String mostrarFormulario(
            @PathVariable("inscripcionId") Long inscripcionId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {

            Inscripcion inscripcion =
                    inscripcionService.obtenerInscripcion(
                            inscripcionId,
                            institucionId);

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
                            .filter(g -> g.getOfertaEducativa().getId()
                                    .equals(inscripcion.getOfertaEducativa().getId()))
                            .toList();

            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre());

            model.addAttribute("inscripcion", inscripcion);
            model.addAttribute("grupos", grupos);
            model.addAttribute("fechaActual", LocalDate.now());

            return "admin-institucional/formulario-integracion-grupo";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/integraciones-grupos";
        }
    }

    // =====================================================
    // REGISTRAR INTEGRACIÓN
    // =====================================================

    @PostMapping("/registrar")
    public String registrar(
            @RequestParam("inscripcionId") Long inscripcionId,
            @RequestParam("grupoAcademicoId") Long grupoAcademicoId,

            @RequestParam("fechaIngreso")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaIngreso,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {

            integracionService.integrarAlumno(
                    inscripcionId,
                    grupoAcademicoId,
                    fechaIngreso,
                    institucionId);

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El alumno fue integrado al grupo académico correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/integraciones-grupos/inscripcion/"
                + inscripcionId;
    }

    // =====================================================
    // FINALIZAR INTEGRACIÓN
    // =====================================================

    @PostMapping("/{integracionId}/finalizar")
    public String finalizar(
            @PathVariable("integracionId") Long integracionId,

            @RequestParam("inscripcionId") Long inscripcionId,

            @RequestParam(name = "fechaEgreso", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaEgreso,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            integracionService.finalizarIntegracion(
                    integracionId,
                    fechaEgreso,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La integración fue finalizada correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/integraciones-grupos/inscripcion/"
                + inscripcionId;
    }

    // =====================================================
    // ANULAR INTEGRACIÓN
    // =====================================================

    @PostMapping("/{integracionId}/anular")
    public String anular(
            @PathVariable("integracionId") Long integracionId,

            @RequestParam("inscripcionId") Long inscripcionId,

            @RequestParam(name = "fechaEgreso", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaEgreso,

            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            integracionService.anularIntegracion(
                    integracionId,
                    fechaEgreso,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La integración fue anulada correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/integraciones-grupos/inscripcion/"
                + inscripcionId;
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
