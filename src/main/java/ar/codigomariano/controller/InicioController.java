
package ar.codigomariano.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class InicioController {

    @GetMapping("/inicio")
    public String mostrarInicio(
            HttpSession session,
            Model model) {

        String rol = (String) session.getAttribute("rolSeleccionado");

        if (rol == null) {
            return "redirect:/seleccionar-perfil";
        }

        model.addAttribute("rol", rol);

        if ("ADMINISTRADOR_ORGANIZACION".equals(rol)) {
            return "redirect:/admin-organizacion";
        }

        if ("ADMINISTRADOR_INSTITUCIONAL".equals(rol)) {
            return "redirect:/admin-institucional";
        }

        if ("ADMINISTRADOR_SEDE".equals(rol)) {
            return "redirect:/admin-sede";
        }

        if ("PRECEPTOR".equals(rol)) {
            return "redirect:/preceptor";
        }

        if ("PROFESOR".equals(rol)) {
            return "redirect:/profesor";
        }

        if ("DIRECTIVO".equals(rol)) {
            return "redirect:/directivo";
        }

        return "inicio";
    }
}
