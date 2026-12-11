
package ar.codigomariano.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.ConsultaHistorialPerfilService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/historial")
public class HistorialPerfilUsuarioController {

    private final ConsultaHistorialPerfilService historialService;
    private final PerfilUsuarioRepository perfilRepository;

    public HistorialPerfilUsuarioController(
            ConsultaHistorialPerfilService historialService,
            PerfilUsuarioRepository perfilRepository) {

        this.historialService = historialService;
        this.perfilRepository = perfilRepository;
    }

    @GetMapping
    public String consultarHistorial(
            Authentication authentication,
            HttpSession session,
            Model model,

            @RequestParam(name = "busqueda", required = false)
            String busqueda,

            @RequestParam(name = "rol", required = false)
            String rol,

            @RequestParam(name = "accion", required = false)
            String accion,

            @RequestParam(name = "fechaDesde", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,

            @RequestParam(name = "fechaHasta", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta) {

        PerfilUsuario perfil =
                obtenerPerfilInstitucional(authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        LocalDateTime desde = fechaDesde != null
                ? fechaDesde.atStartOfDay()
                : null;

        LocalDateTime hasta = fechaHasta != null
                ? fechaHasta.atTime(LocalTime.MAX)
                : null;

        try {

            List<?> movimientos =
                    historialService.buscarHistorialInstitucional(
                            perfil.getInstitucion().getId(),
                            busqueda,
                            rol,
                            accion,
                            desde,
                            hasta
                    );

            model.addAttribute("movimientos", movimientos);
            model.addAttribute("busqueda", busqueda);
            model.addAttribute("rolSeleccionado", rol);
            model.addAttribute("accionSeleccionada", accion);
            model.addAttribute("fechaDesde", fechaDesde);
            model.addAttribute("fechaHasta", fechaHasta);

            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre()
            );

        } catch (IllegalArgumentException | DateTimeParseException e) {

            model.addAttribute("movimientos", List.of());
            model.addAttribute("mensajeError", e.getMessage());

            model.addAttribute("busqueda", busqueda);
            model.addAttribute("rolSeleccionado", rol);
            model.addAttribute("accionSeleccionada", accion);
            model.addAttribute("fechaDesde", fechaDesde);
            model.addAttribute("fechaHasta", fechaHasta);

            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre()
            );
        }

        return "admin-institucional/historial";
    }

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

