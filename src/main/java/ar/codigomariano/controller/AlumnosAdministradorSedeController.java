
package ar.codigomariano.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.AlumnoService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-sede/alumnos")
public class AlumnosAdministradorSedeController {

    private final PerfilUsuarioRepository perfilRepository;
    private final AlumnoService alumnoService;

    public AlumnosAdministradorSedeController(
            PerfilUsuarioRepository perfilRepository,
            AlumnoService alumnoService) {
        this.perfilRepository = perfilRepository;
        this.alumnoService = alumnoService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String listarAlumnos(
            Authentication authentication,
            HttpSession session,
            Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        Object perfilIdObj = session.getAttribute("perfilUsuarioId");

        if (!(perfilIdObj instanceof Long perfilId)) {
            return "redirect:/acceso-denegado";
        }

        Object rolObj = session.getAttribute("rolSeleccionado");

        if (!RolUsuario.ADMINISTRADOR_SEDE.name().equals(rolObj)) {
            return "redirect:/acceso-denegado";
        }

        PerfilUsuario perfil = perfilRepository
                .findByIdAndIdentidadUsuarioDniAndActivoTrue(
                        perfilId,
                        authentication.getName())
                .orElse(null);

        if (perfil == null
                || perfil.getRol() != RolUsuario.ADMINISTRADOR_SEDE) {
            return "redirect:/acceso-denegado";
        }

        perfil = perfilRepository
                .findWithAmbitosById(perfilId)
                .orElse(null);

        if (perfil == null
                || !perfil.isActivo()
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()
                || perfil.getInstitucion() == null
                || !perfil.getInstitucion().isActiva()
                || perfil.getSede() == null
                || !perfil.getSede().isActiva()
                || perfil.getSede().getInstitucion() == null
                || !perfil.getSede().getInstitucion().getId()
                        .equals(perfil.getInstitucion().getId())) {
            return "redirect:/acceso-denegado";
        }

        Long sedeId = perfil.getSede().getId();

        List<Alumno> alumnos = alumnoService.listarPorSede(sedeId);

        model.addAttribute("alumnos", alumnos);
        model.addAttribute("nombreSede", perfil.getSede().getNombre());
        model.addAttribute("nombreInstitucion",
                perfil.getInstitucion().getNombre());

        return "admin-sede/alumnos";
    }
}

