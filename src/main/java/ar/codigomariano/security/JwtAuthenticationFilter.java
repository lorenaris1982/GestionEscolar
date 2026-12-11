
package ar.codigomariano.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final PerfilUsuarioRepository perfilUsuarioRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            PerfilUsuarioRepository perfilUsuarioRepository) {

        this.jwtService = jwtService;
        this.perfilUsuarioRepository = perfilUsuarioRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String cabecera = request.getHeader("Authorization");

        if (cabecera == null || !cabecera.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = cabecera.substring(7);

        try {
            Claims claims = jwtService.validarToken(token);

            String dni = claims.getSubject();
            Object perfilIdClaim = claims.get("perfilId");

            if (dni == null || !(perfilIdClaim instanceof Number)) {
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "El token no contiene una identidad y un perfil válidos."
                );
                return;
            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                Long perfilId = ((Number) perfilIdClaim).longValue();

                PerfilUsuario perfil = perfilUsuarioRepository
                        .findByIdAndIdentidadUsuarioDniAndActivoTrue(
                                perfilId,
                                dni
                        )
                        .orElse(null);

                if (perfil == null
                        || perfil.getRol() == null
                        || !perfilDisponible(perfil)) {
                    response.sendError(
                            HttpServletResponse.SC_UNAUTHORIZED,
                            "El perfil no está disponible para operar."
                    );
                    return;
                }

                SimpleGrantedAuthority autoridad =
                        new SimpleGrantedAuthority(
                                "ROLE_" + perfil.getRol().name()
                        );

                User usuario = new User(
                        dni,
                        "",
                        List.of(autoridad)
                );

                UsernamePasswordAuthenticationToken autenticacion =
                        new UsernamePasswordAuthenticationToken(
                                usuario,
                                null,
                                usuario.getAuthorities()
                        );

                autenticacion.setDetails(
                        new PerfilAuthenticationDetails(
                                request,
                                perfil.getId()
                        )
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(autenticacion);
            }

        } catch (JwtException | IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Token JWT inválido o vencido."
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
    
    private boolean perfilDisponible(PerfilUsuario perfil) {

        if (perfil.getOrganizacion() != null
                && !perfil.getOrganizacion().isActiva()) {
            return false;
        }

        if (perfil.getInstitucion() != null
                && !perfil.getInstitucion().isActiva()) {
            return false;
        }

        if (perfil.getSede() != null
                && !perfil.getSede().isActiva()) {
            return false;
        }

        return true;
    }
}


