
package ar.codigomariano.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.InstitucionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class InstitucionesOrganizacionController {

    private final PerfilUsuarioRepository perfilRepository;
    private final InstitucionService institucionService;

    public InstitucionesOrganizacionController(
            PerfilUsuarioRepository perfilRepository,
            InstitucionService institucionService) {

        this.perfilRepository = perfilRepository;
        this.institucionService = institucionService;
    }

    @GetMapping("/admin-organizacion/instituciones")
    @Transactional(readOnly = true)
    public String listarInstituciones(
            Authentication authentication,
            HttpSession session,
            Model model) {

        if (authentication == null) {
            throw new AccessDeniedException("Acceso no autorizado.");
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
                .findByIdAndIdentidadUsuarioDniAndActivoTrue(
                        (Long) perfilId,
                        authentication.getName()
                )
                .orElseThrow(() -> new AccessDeniedException(
                        "El perfil no está autorizado."
                ));

        if (perfil.getRol().name()
                    .equals("ADMINISTRADOR_ORGANIZACION") == false
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()
                || !perfil.getOrganizacion().getId()
                        .equals((Long) organizacionId)) {

            throw new AccessDeniedException(
                    "No tenés permisos para consultar esta organización."
            );
        }

        model.addAttribute(
                "organizacion",
                perfil.getOrganizacion()
        );

        model.addAttribute(
                "instituciones",
                institucionService.listarInstitucionesPorOrganizacion(
                        perfil.getOrganizacion().getId()
                )
        );

        return "admin-organizacion/instituciones";
    }
}
