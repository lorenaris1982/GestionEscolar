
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

import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.NivelEducativo;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.SedeRepository;
import ar.codigomariano.service.OfertaEducativaService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/ofertas-educativas")
public class OfertaEducativaController {

    private final PerfilUsuarioRepository perfilRepository;
    private final SedeRepository sedeRepository;
    private final OfertaEducativaService ofertaService;

    public OfertaEducativaController(
            PerfilUsuarioRepository perfilRepository,
            SedeRepository sedeRepository,
            OfertaEducativaService ofertaService) {

        this.perfilRepository = perfilRepository;
        this.sedeRepository = sedeRepository;
        this.ofertaService = ofertaService;
    }

    // =====================================================
    // LISTAR OFERTAS EDUCATIVAS
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listarOfertas(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Institucion institucion = perfil.getInstitucion();

        model.addAttribute(
                "nombreInstitucion",
                institucion.getNombre());

        model.addAttribute(
                "ofertas",
                ofertaService.listarPorInstitucion(institucion.getId()));

        return "admin-institucional/ofertas-educativas";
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

        cargarDatosFormulario(model, perfil.getInstitucion());

        return "admin-institucional/formulario-oferta-educativa";
    }

    // =====================================================
    // REGISTRAR OFERTA EDUCATIVA
    // =====================================================

    @PostMapping("/registrar")
    public String registrarOferta(
            @RequestParam("nivelEducativo")
                    NivelEducativo nivelEducativo,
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

        try {

            ofertaService.registrar(
                    nivelEducativo,
                    perfil.getInstitucion().getId(),
                    sedeId);

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La oferta educativa se registró correctamente.");

            return "redirect:/admin-institucional/ofertas-educativas";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/ofertas-educativas/registrar";
        }
    }

    // =====================================================
    // DESACTIVAR OFERTA EDUCATIVA
    // =====================================================

    @PostMapping("/{ofertaId}/desactivar")
    public String desactivarOferta(
            @PathVariable("ofertaId") Long ofertaId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            ofertaService.desactivar(
                    ofertaId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La oferta educativa se desactivó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/ofertas-educativas";
    }

    // =====================================================
    // REACTIVAR OFERTA EDUCATIVA
    // =====================================================

    @PostMapping("/{ofertaId}/reactivar")
    public String reactivarOferta(
            @PathVariable("ofertaId") Long ofertaId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            ofertaService.reactivar(
                    ofertaId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La oferta educativa se reactivó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/ofertas-educativas";
    }

    // =====================================================
    // DATOS DEL FORMULARIO
    // =====================================================

    private void cargarDatosFormulario(
            Model model,
            Institucion institucion) {

        model.addAttribute(
                "nombreInstitucion",
                institucion.getNombre());

        model.addAttribute(
                "nivelesEducativos",
                NivelEducativo.values());

        model.addAttribute(
                "sedes",
                sedeRepository.findByInstitucionIdAndActivaTrue(
                        institucion.getId()));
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

