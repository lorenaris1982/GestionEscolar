
package ar.codigomariano.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class PerfilActivoFilter extends OncePerRequestFilter {

    private final PerfilUsuarioRepository perfilRepository;

    private final HttpSessionSecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public PerfilActivoFilter(PerfilUsuarioRepository perfilRepository) {
        this.perfilRepository = perfilRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null) {
            filterChain.doFilter(request, response);
            return;
        }

        Object perfilId = session.getAttribute("perfilUsuarioId");

        // Sin perfil seleccionado, no hay contexto institucional
        // que validar. El Administrador General también queda separado.
        if (perfilId == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // Si existe un atributo de perfil pero tiene un tipo incorrecto,
        // retiramos el contexto para evitar inconsistencias.
        if (!(perfilId instanceof Long)) {
            invalidarPerfil(request, response, session);
            return;
        }

        Authentication autenticacionActual =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacionActual == null
                || !autenticacionActual.isAuthenticated()) {
            invalidarPerfil(request, response, session);
            return;
        }

        PerfilUsuario perfil = perfilRepository
                .findWithAmbitosById((Long) perfilId)
                .orElse(null);

        boolean disponible = perfilDisponible(
                perfil,
                autenticacionActual.getName()
        );

        if (!disponible) {
            invalidarPerfil(request, response, session);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean perfilDisponible(
            PerfilUsuario perfil,
            String dniAutenticado) {

        if (perfil == null
                || !perfil.isActivo()
                || perfil.getRol() == null
                || perfil.getIdentidadUsuario() == null
                || dniAutenticado == null
                || dniAutenticado.isBlank()) {
            return false;
        }

        // El perfil debe pertenecer a la identidad autenticada.
        if (perfil.getIdentidadUsuario().getDni() == null
                || !perfil.getIdentidadUsuario().getDni()
                        .equals(dniAutenticado)) {
            return false;
        }

        // Todo perfil institucional debe tener una organización.
        if (perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()) {
            return false;
        }

        // Si tiene institución, debe estar activa y pertenecer
        // a la organización del perfil.
        if (perfil.getInstitucion() != null) {

            if (!perfil.getInstitucion().isActiva()) {
                return false;
            }

            if (perfil.getInstitucion().getOrganizacion() == null
                    || !perfil.getInstitucion().getOrganizacion()
                            .getId().equals(
                                    perfil.getOrganizacion().getId())) {
                return false;
            }
        }

        // Si tiene sede, debe estar activa y pertenecer
        // a la institución del perfil.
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

        // Un Administrador de Sede siempre necesita
        // institución y sede válidas.
        if (perfil.getRol() == RolUsuario.ADMINISTRADOR_SEDE) {

            if (perfil.getInstitucion() == null
                    || perfil.getSede() == null) {
                return false;
            }
        }

        return true;
    }

    private void invalidarPerfil(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session)
            throws IOException {

        // Eliminamos todos los datos del perfil seleccionado.
        session.removeAttribute("perfilUsuarioId");
        session.removeAttribute("rolSeleccionado");
        session.removeAttribute("organizacionId");
        session.removeAttribute("institucionId");
        session.removeAttribute("sedeId");

        Authentication autenticacionActual =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacionActual != null) {

            // Conservamos la identidad autenticada,
            // pero retiramos los permisos del perfil anterior.
            UsernamePasswordAuthenticationToken autenticacionBase =
                    new UsernamePasswordAuthenticationToken(
                            autenticacionActual.getPrincipal(),
                            null,
                            List.of()
                    );

            autenticacionBase.setDetails(
                    autenticacionActual.getDetails()
            );

            SecurityContext nuevoContexto =
                    SecurityContextHolder.createEmptyContext();

            nuevoContexto.setAuthentication(autenticacionBase);

            SecurityContextHolder.setContext(nuevoContexto);

            securityContextRepository.saveContext(
                    nuevoContexto,
                    request,
                    response
            );

        } else {
            SecurityContextHolder.clearContext();
        }

        response.sendRedirect(
                request.getContextPath()
                        + "/seleccionar-perfil?perfilNoDisponible"
        );
    }
}

