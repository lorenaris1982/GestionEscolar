
package ar.codigomariano.security;

import org.springframework.security.web.authentication.WebAuthenticationDetails;

import jakarta.servlet.http.HttpServletRequest;

public class PerfilAuthenticationDetails extends WebAuthenticationDetails {

    private static final long serialVersionUID = 1L;

    private final Long perfilId;

    public PerfilAuthenticationDetails(
            HttpServletRequest request,
            Long perfilId) {

        super(request);
        this.perfilId = perfilId;
    }

    public Long getPerfilId() {
        return perfilId;
    }
}
