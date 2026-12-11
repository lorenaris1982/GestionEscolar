
package ar.codigomariano.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.service.AlumnoService;

@Controller
public class AlumnoController {

    private final AlumnoService alumnoService;

    public AlumnoController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }

    @GetMapping("/alumno/modificar")
    public String mostrarFormularioModificar(
            HttpSession session,
            Model model) {

        Alumno alumno = obtenerAlumnoSeleccionado(session);

        if (alumno == null) {
            return "redirect:/seleccionar-perfil";
        }

        IdentidadUsuario identidad = alumno.getIdentidadUsuario();

        model.addAttribute("alumno", alumno);
        model.addAttribute("identidad", identidad);

        return "modificar-alumno";
    }

    @PostMapping("/alumno/modificar")
    public String modificarDatos(
            @RequestParam("mail") String mail,
            @RequestParam("telefono") String telefono,
            HttpSession session) {

        Alumno alumno = obtenerAlumnoSeleccionado(session);

        if (alumno == null) {
            return "redirect:/seleccionar-perfil";
        }

        Alumno actualizado = alumnoService.actualizarDatosContacto(
                alumno.getId(),
                mail,
                telefono
        );

        session.setAttribute("alumno", actualizado);

        return "redirect:/alumno/portal";
    }

    @GetMapping("/alumno/portal")
    public String mostrarPortal(
            Authentication authentication,
            HttpSession session,
            Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        Alumno alumno = obtenerAlumnoSeleccionado(session);

        if (alumno == null) {
            return "redirect:/seleccionar-perfil";
        }

        IdentidadUsuario identidad = alumno.getIdentidadUsuario();

        session.setAttribute("alumno", alumno);

        model.addAttribute("alumno", alumno);
        model.addAttribute("identidad", identidad);

        return "portal-alumno";
    }

    private Alumno obtenerAlumnoSeleccionado(HttpSession session) {

        Object perfilId = session.getAttribute("perfilUsuarioId");

        if (!(perfilId instanceof Long)) {
            return null;
        }

        try {
            return alumnoService.buscarPorPerfilId((Long) perfilId);

        } catch (RuntimeException e) {
            return null;
        }
    }
}

