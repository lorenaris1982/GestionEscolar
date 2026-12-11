
package ar.codigomariano.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;

@Controller
public class AdministradorInstitucionalPanelController {

    private final PerfilUsuarioRepository perfilRepository;

    public AdministradorInstitucionalPanelController(
            PerfilUsuarioRepository perfilRepository) {
        this.perfilRepository = perfilRepository;
    }

    @GetMapping("/admin-institucional")
    @Transactional(readOnly = true)
    public String mostrarPanel(
            Authentication authentication,
            HttpSession session,
            Model model) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        Object perfilIdObj = session.getAttribute("perfilUsuarioId");
        Object institucionIdObj = session.getAttribute("institucionId");
        Object rolObj = session.getAttribute("rolSeleccionado");

        if (!(perfilIdObj instanceof Long perfilId)
                || !(institucionIdObj instanceof Long institucionId)
                || !RolUsuario.ADMINISTRADOR_INSTITUCIONAL.name().equals(rolObj)) {
            return "redirect:/acceso-denegado";
        }

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById(perfilId)
                .orElse(null);

        if (perfil == null
                || perfil.getRol() != RolUsuario.ADMINISTRADOR_INSTITUCIONAL
                || perfil.getInstitucion() == null
                || !perfil.getInstitucion().isActiva()
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()
                || !perfil.getInstitucion().getId().equals(institucionId)
                || perfil.getIdentidadUsuario() == null
                || !perfil.getIdentidadUsuario().getDni()
                        .equals(authentication.getName())){
            return "redirect:/acceso-denegado";
        }

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute(
                "nombreAdministrador",
                perfil.getIdentidadUsuario().getNombre() + " "
                        + perfil.getIdentidadUsuario().getApellido());

        return "admin-institucional/inicio";
    }
}

