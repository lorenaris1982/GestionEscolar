
package ar.codigomariano.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdministradorOrganizacionPanelController {

    private final PerfilUsuarioRepository perfilRepository;

    public AdministradorOrganizacionPanelController(
            PerfilUsuarioRepository perfilRepository) {
        this.perfilRepository = perfilRepository;
    }

    @GetMapping("/admin-organizacion")
    @Transactional(readOnly = true)
    public String mostrarPanel(
            Authentication authentication,
            HttpSession session,
            Model model) {

        if (authentication == null
                || !authentication.getAuthorities().contains(
                        new SimpleGrantedAuthority(
                                "ROLE_ADMINISTRADOR_ORGANIZACION"))) {
            throw new AccessDeniedException(
                    "No tenés permisos para acceder a este panel."
            );
        }

        Object perfilId = session.getAttribute("perfilUsuarioId");
        Object organizacionId = session.getAttribute("organizacionId");

        if (!(perfilId instanceof Long)
                || !(organizacionId instanceof Long)
                || !"ADMINISTRADOR_ORGANIZACION".equals(
                        session.getAttribute("rolSeleccionado"))) {
            throw new AccessDeniedException(
                    "No hay un perfil de organización válido seleccionado."
            );
        }

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById((Long) perfilId)
                .orElseThrow(() -> new AccessDeniedException(
                        "El perfil seleccionado no existe."
                ));

        if (!perfil.isActivo()
                || perfil.getRol().name()
                        .equals("ADMINISTRADOR_ORGANIZACION") == false
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()
                || !perfil.getOrganizacion().getId()
                        .equals((Long) organizacionId)) {

            throw new AccessDeniedException(
                    "El perfil no tiene acceso a esta organización."
            );
        }

        model.addAttribute(
                "nombreOrganizacion",
                perfil.getOrganizacion().getNombre()
        );

        model.addAttribute(
                "nombreAdministrador",
                perfil.getIdentidadUsuario().getNombre() + " "
                        + perfil.getIdentidadUsuario().getApellido()
        );

        return "admin-organizacion/inicio";
    }
}
