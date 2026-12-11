
package ar.codigomariano.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import ar.codigomariano.ejemplo1.domain.AdministradorGeneral;
import ar.codigomariano.ejemplo1.domain.Usuario;
import ar.codigomariano.repository.AdministradorGeneralRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AdministradorGeneralAuthenticationSuccessHandler
        implements AuthenticationSuccessHandler {

    private final AdministradorGeneralRepository administradorRepository;

    public AdministradorGeneralAuthenticationSuccessHandler(
            AdministradorGeneralRepository administradorRepository) {
        this.administradorRepository = administradorRepository;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        String dni = authentication.getName();

        var administrador =
                administradorRepository.findByDni(dni);

        if (administrador.isPresent()) {

            if (!Usuario.ESTADO_ACTIVO.equals(
                    administrador.get().getEstado())) {

                response.sendRedirect(
                        request.getContextPath() + "/login?error"
                );
                return;
            }

            response.sendRedirect(
                    request.getContextPath() + "/admin-general"
            );
            return;
        }

        response.sendRedirect(
                request.getContextPath() + "/seleccionar-perfil"
        );
    }
}
     