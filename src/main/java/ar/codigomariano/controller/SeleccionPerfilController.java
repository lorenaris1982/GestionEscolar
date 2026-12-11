
package ar.codigomariano.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class SeleccionPerfilController {

    private final PerfilUsuarioRepository perfilUsuarioRepository;

    private final HttpSessionSecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public SeleccionPerfilController(
            PerfilUsuarioRepository perfilUsuarioRepository) {

        this.perfilUsuarioRepository = perfilUsuarioRepository;
    }

    @GetMapping("/seleccionar-perfil")
    @Transactional(readOnly = true)
    public String mostrarPerfiles(
            Authentication authentication,
            Model model) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        List<PerfilUsuario> perfiles =
                perfilUsuarioRepository
                        .findByIdentidadUsuarioDniAndActivoTrue(
                                authentication.getName()
                        );

        List<Map<String, Object>> opciones = new ArrayList<>();

        for (PerfilUsuario perfil : perfiles) {

            if (!perfilDisponible(perfil)) {
                continue;
            }

            Map<String, Object> opcion = new HashMap<>();

            opcion.put("id", perfil.getId());
            opcion.put("rol", perfil.getRol().name());

            opcion.put(
                    "organizacion",
                    perfil.getOrganizacion() != null
                            ? perfil.getOrganizacion().getNombre()
                            : null
            );

            opcion.put(
                    "institucion",
                    perfil.getInstitucion() != null
                            ? perfil.getInstitucion().getNombre()
                            : null
            );

            opcion.put(
                    "sede",
                    perfil.getSede() != null
                            ? perfil.getSede().getNombre()
                            : null
            );

            opciones.add(opcion);
        }

        model.addAttribute("perfiles", opciones);

        return "seleccionar-perfil";
    }

    @PostMapping("/seleccionar-perfil")
    @Transactional(readOnly = true)
    public String seleccionarPerfil(
            @RequestParam("perfilId") Long perfilId,
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || perfilId == null) {
            return "redirect:/login";
        }

        // El perfil debe pertenecer al DNI autenticado.
        PerfilUsuario perfil = perfilUsuarioRepository
                .findByIdAndIdentidadUsuarioDniAndActivoTrue(
                        perfilId,
                        authentication.getName()
                )
                .orElse(null);

        if (perfil == null || !perfilDisponible(perfil)) {
            return "redirect:/seleccionar-perfil?error";
        }

        SimpleGrantedAuthority autoridad =
                new SimpleGrantedAuthority(
                        "ROLE_" + perfil.getRol().name()
                );

        UsernamePasswordAuthenticationToken nuevaAutenticacion =
                new UsernamePasswordAuthenticationToken(
                        authentication.getPrincipal(),
                        null,
                        List.of(autoridad)
                );

        nuevaAutenticacion.setDetails(authentication.getDetails());

        SecurityContext contexto =
                SecurityContextHolder.createEmptyContext();

        contexto.setAuthentication(nuevaAutenticacion);

        SecurityContextHolder.setContext(contexto);

        securityContextRepository.saveContext(
                contexto,
                request,
                response
        );

        session.setAttribute("perfilUsuarioId", perfil.getId());
        session.setAttribute("rolSeleccionado", perfil.getRol().name());

        session.setAttribute(
                "organizacionId",
                perfil.getOrganizacion() != null
                        ? perfil.getOrganizacion().getId()
                        : null
        );

        session.setAttribute(
                "institucionId",
                perfil.getInstitucion() != null
                        ? perfil.getInstitucion().getId()
                        : null
        );

        session.setAttribute(
                "sedeId",
                perfil.getSede() != null
                        ? perfil.getSede().getId()
                        : null
        );

        if (perfil.getRol() == RolUsuario.ALUMNO) {
            return "redirect:/alumno/portal";
        }

        return "redirect:/inicio";
    }

    private boolean perfilDisponible(PerfilUsuario perfil) {

        if (perfil == null
                || !perfil.isActivo()
                || perfil.getRol() == null
                || perfil.getIdentidadUsuario() == null) {
            return false;
        }

        // Validar organización.
        if (perfil.getOrganizacion() != null
                && !perfil.getOrganizacion().isActiva()) {
            return false;
        }

        // Validar institución y su relación con la organización.
        if (perfil.getInstitucion() != null) {

            if (!perfil.getInstitucion().isActiva()) {
                return false;
            }

            if (perfil.getInstitucion().getOrganizacion() == null) {
                return false;
            }

            if (perfil.getOrganizacion() == null
                    || !perfil.getInstitucion().getOrganizacion().getId()
                            .equals(perfil.getOrganizacion().getId())) {
                return false;
            }
        }

        // Validar sede y su pertenencia a la institución.
        if (perfil.getSede() != null) {

            if (!perfil.getSede().isActiva()
                    || perfil.getInstitucion() == null
                    || perfil.getSede().getInstitucion() == null) {
                return false;
            }

            if (!perfil.getSede().getInstitucion().getId()
                    .equals(perfil.getInstitucion().getId())) {
                return false;
            }
        }

        // El administrador de sede necesita ambos ámbitos.
        if (perfil.getRol() == RolUsuario.ADMINISTRADOR_SEDE) {

            if (perfil.getInstitucion() == null
                    || perfil.getSede() == null) {
                return false;
            }
        }

        return true;
    }
}

