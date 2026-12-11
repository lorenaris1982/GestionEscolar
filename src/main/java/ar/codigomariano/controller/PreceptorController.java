
package ar.codigomariano.controller;

import java.util.List;


import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.AsignacionPreceptorService;
import ar.codigomariano.ejemplo1.domain.AsignacionPreceptor;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;

@Controller
@RequestMapping("/preceptor")
public class PreceptorController {

    private final PerfilUsuarioRepository perfilUsuarioRepository;
    private final AsignacionPreceptorService asignacionPreceptorService;

    public PreceptorController(
            PerfilUsuarioRepository perfilUsuarioRepository,
            AsignacionPreceptorService asignacionPreceptorService) {

        this.perfilUsuarioRepository = perfilUsuarioRepository;
        this.asignacionPreceptorService = asignacionPreceptorService;
    }

    @GetMapping
    public String mostrarPanel(
            Authentication authentication,
            HttpSession session,
            Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        Long perfilUsuarioId =
                (Long) session.getAttribute("perfilUsuarioId");

        Long institucionId =
                (Long) session.getAttribute("institucionId");

        String rol =
                (String) session.getAttribute("rolSeleccionado");

        if (perfilUsuarioId == null
                || institucionId == null
                || !RolUsuario.PRECEPTOR.name().equals(rol)) {
            return "redirect:/seleccionar-perfil";
        }

        PerfilUsuario perfil = perfilUsuarioRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElse(null);

        if (perfil == null
                || !perfil.isActivo()
                || perfil.getRol() != RolUsuario.PRECEPTOR
                || perfil.getIdentidadUsuario() == null
                || !perfil.getIdentidadUsuario().getDni()
                        .equals(authentication.getName())
                || perfil.getInstitucion() == null
                || !perfil.getInstitucion().isActiva()
                || perfil.getInstitucion().getId().longValue()
                        != institucionId.longValue()
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()) {

            session.invalidate();
            return "redirect:/login";
        }

        List<AsignacionPreceptor> asignaciones =
                asignacionPreceptorService.listarPorPreceptor(
                        perfilUsuarioId,
                        institucionId
                );

        model.addAttribute("perfil", perfil);
        model.addAttribute("institucion", perfil.getInstitucion());
        model.addAttribute("asignaciones", asignaciones);
        model.addAttribute("fechaActual", LocalDate.now());

        return "preceptor/panel";
    }
}
