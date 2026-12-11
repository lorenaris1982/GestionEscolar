
package ar.codigomariano.controller;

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

import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.TipoGrupoAcademico;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.SedeRepository;
import ar.codigomariano.service.GrupoAcademicoService;
import ar.codigomariano.service.OfertaEducativaService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/grupos-academicos")
public class GrupoAcademicoController {

    private final PerfilUsuarioRepository perfilRepository;
    private final SedeRepository sedeRepository;
    private final OfertaEducativaService ofertaService;
    private final GrupoAcademicoService grupoService;

    public GrupoAcademicoController(
            PerfilUsuarioRepository perfilRepository,
            SedeRepository sedeRepository,
            OfertaEducativaService ofertaService,
            GrupoAcademicoService grupoService) {

        this.perfilRepository = perfilRepository;
        this.sedeRepository = sedeRepository;
        this.ofertaService = ofertaService;
        this.grupoService = grupoService;
    }

    // =====================================================
    // LISTAR GRUPOS ACADÉMICOS
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listarGrupos(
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
                        "grupos",
                        grupoService.listarPorOferta(
                                ofertaId, institucionId));

                model.addAttribute("ofertaSeleccionada", ofertaId);

            } catch (IllegalArgumentException e) {
                model.addAttribute("mensajeError", e.getMessage());
                model.addAttribute("grupos", java.util.Collections.emptyList());
            }
        } else {
            model.addAttribute("grupos", java.util.Collections.emptyList());
        }

        return "admin-institucional/grupos-academicos";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE GRUPO PRINCIPAL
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

        cargarDatosFormulario(model, perfil);

        return "admin-institucional/formulario-grupo-academico";
    }

    // =====================================================
    // REGISTRAR GRUPO PRINCIPAL
    // =====================================================

    @PostMapping("/registrar")
    public String registrarGrupo(
            @RequestParam("nombre") String nombre,
            @RequestParam(name = "codigo", required = false)
                    String codigo,
            @RequestParam("tipo") TipoGrupoAcademico tipo,
            @RequestParam(name = "turno", required = false)
                    String turno,
            @RequestParam("ofertaEducativaId")
                    Long ofertaEducativaId,
            @RequestParam(name = "sedeId", required = false)
                    Long sedeId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {

            grupoService.registrarGrupoPrincipal(
                    nombre,
                    codigo,
                    tipo,
                    turno,
                    ofertaEducativaId,
                    sedeId,
                    institucionId);

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El grupo académico se registró correctamente.");

            return "redirect:/admin-institucional/grupos-academicos?ofertaId="
                    + ofertaEducativaId;

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/grupos-academicos/registrar";
        }
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE SUBGRUPO O DIVISIÓN
    // =====================================================

    @GetMapping("/registrar-subgrupo/{grupoPadreId}")
    @Transactional(readOnly = true)
    public String mostrarFormularioSubgrupo(
            @PathVariable("grupoPadreId") Long grupoPadreId,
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

            GrupoAcademico padre = grupoService.obtenerGrupo(
                    grupoPadreId,
                    perfil.getInstitucion().getId());

            model.addAttribute("grupoPadre", padre);

            model.addAttribute(
                    "tiposGrupo",
                    TipoGrupoAcademico.values());

            model.addAttribute(
                    "sedes",
                    sedeRepository.findByInstitucionIdAndActivaTrue(
                            perfil.getInstitucion().getId()));

            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre());

            return "admin-institucional/formulario-subgrupo";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/grupos-academicos";
        }
    }

    // =====================================================
    // REGISTRAR SUBGRUPO O DIVISIÓN
    // =====================================================

    @PostMapping("/registrar-subgrupo")
    public String registrarSubgrupo(
            @RequestParam("nombre") String nombre,
            @RequestParam(name = "codigo", required = false)
                    String codigo,
            @RequestParam("tipo") TipoGrupoAcademico tipo,
            @RequestParam(name = "turno", required = false)
                    String turno,
            @RequestParam("grupoPadreId") Long grupoPadreId,
            @RequestParam(name = "sedeId", required = false)
                    Long sedeId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {

            GrupoAcademico padre = grupoService.obtenerGrupo(
                    grupoPadreId, institucionId);

            Long ofertaId = padre.getOfertaEducativa().getId();

            grupoService.registrarSubgrupo(
                    nombre,
                    codigo,
                    tipo,
                    turno,
                    grupoPadreId,
                    sedeId,
                    institucionId);

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La división o subgrupo se registró correctamente.");

            return "redirect:/admin-institucional/grupos-academicos?ofertaId="
                    + ofertaId;

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/grupos-academicos/registrar-subgrupo/"
                    + grupoPadreId;
        }
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE EDICIÓN
    // =====================================================

    @GetMapping("/{grupoId}/editar")
    @Transactional(readOnly = true)
    public String mostrarFormularioEdicion(
            @PathVariable("grupoId") Long grupoId,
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

            GrupoAcademico grupo = grupoService.obtenerGrupo(
                    grupoId,
                    perfil.getInstitucion().getId());

            model.addAttribute("grupo", grupo);

            cargarDatosFormulario(model, perfil);

            return "admin-institucional/formulario-editar-grupo";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/grupos-academicos";
        }
    }

    // =====================================================
    // EDITAR GRUPO
    // =====================================================

    @PostMapping("/{grupoId}/editar")
    public String editarGrupo(
            @PathVariable("grupoId") Long grupoId,
            @RequestParam("nombre") String nombre,
            @RequestParam(name = "codigo", required = false)
                    String codigo,
            @RequestParam("tipo") TipoGrupoAcademico tipo,
            @RequestParam(name = "turno", required = false)
                    String turno,
            @RequestParam(name = "sedeId", required = false)
                    Long sedeId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {

            GrupoAcademico grupo = grupoService.obtenerGrupo(
                    grupoId, institucionId);

            Long ofertaId = grupo.getOfertaEducativa().getId();

            grupoService.editarGrupo(
                    grupoId,
                    nombre,
                    codigo,
                    tipo,
                    turno,
                    sedeId,
                    institucionId);

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El grupo académico se actualizó correctamente.");

            return "redirect:/admin-institucional/grupos-academicos?ofertaId="
                    + ofertaId;

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/grupos-academicos/"
                    + grupoId + "/editar";
        }
    }

    // =====================================================
    // DESACTIVAR GRUPO
    // =====================================================

    @PostMapping("/{grupoId}/desactivar")
    public String desactivarGrupo(
            @PathVariable("grupoId") Long grupoId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            GrupoAcademico grupo = grupoService.obtenerGrupo(
                    grupoId, perfil.getInstitucion().getId());

            Long ofertaId = grupo.getOfertaEducativa().getId();

            grupoService.desactivarGrupo(
                    grupoId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El grupo académico se desactivó correctamente.");

            return "redirect:/admin-institucional/grupos-academicos?ofertaId="
                    + ofertaId;

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/grupos-academicos";
        }
    }

    // =====================================================
    // REACTIVAR GRUPO
    // =====================================================

    @PostMapping("/{grupoId}/reactivar")
    public String reactivarGrupo(
            @PathVariable("grupoId") Long grupoId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            GrupoAcademico grupo = grupoService.obtenerGrupo(
                    grupoId, perfil.getInstitucion().getId());

            Long ofertaId = grupo.getOfertaEducativa().getId();

            grupoService.reactivarGrupo(
                    grupoId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El grupo académico se reactivó correctamente.");

            return "redirect:/admin-institucional/grupos-academicos?ofertaId="
                    + ofertaId;

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/grupos-academicos";
        }
    }

    // =====================================================
    // CARGAR DATOS DE LOS FORMULARIOS
    // =====================================================

    private void cargarDatosFormulario(
            Model model,
            PerfilUsuario perfil) {

        Long institucionId = perfil.getInstitucion().getId();

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute(
                "ofertas",
                ofertaService.listarPorInstitucion(institucionId));

        model.addAttribute(
                "tiposGrupo",
                TipoGrupoAcademico.values());

        model.addAttribute(
                "sedes",
                sedeRepository.findByInstitucionIdAndActivaTrue(
                        institucionId));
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
