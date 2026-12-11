
package ar.codigomariano.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.codigomariano.ejemplo1.domain.AdministradorGeneral;
import ar.codigomariano.ejemplo1.domain.Usuario;
import ar.codigomariano.repository.AdministradorGeneralRepository;
import ar.codigomariano.service.AdministradorOrganizacionService;
import ar.codigomariano.service.InstitucionService;

@Controller
public class AdministradorOrganizacionController {

    private final AdministradorGeneralRepository administradorRepository;
    private final AdministradorOrganizacionService administradorOrganizacionService;
    private final InstitucionService institucionService;

    public AdministradorOrganizacionController(
            AdministradorGeneralRepository administradorRepository,
            AdministradorOrganizacionService administradorOrganizacionService,
            InstitucionService institucionService) {

        this.administradorRepository = administradorRepository;
        this.administradorOrganizacionService = administradorOrganizacionService;
        this.institucionService = institucionService;
    }

    private void validarAdministradorGeneral(Authentication authentication) {

        if (authentication == null) {
            throw new AccessDeniedException("Acceso no autorizado.");
        }

        AdministradorGeneral administrador =
                administradorRepository.findByDni(authentication.getName())
                        .orElseThrow(() -> new AccessDeniedException(
                                "No tenés permisos para esta operación."
                        ));

        if (!Usuario.ESTADO_ACTIVO.equals(administrador.getEstado())) {
            throw new AccessDeniedException(
                    "El Administrador General no se encuentra activo."
            );
        }
    }

    @GetMapping("/admin-general/administradores-organizacion")
    public String mostrarAdministradoresOrganizacion(
            Authentication authentication,
            org.springframework.ui.Model model) {

        validarAdministradorGeneral(authentication);

        model.addAttribute(
                "organizaciones",
                institucionService.listarOrganizaciones()
        );

        return "admin-general/administradores-organizacion";
    }

    @PostMapping("/admin-general/administradores-organizacion/registrar")
    public String registrarAdministradorOrganizacion(
            @RequestParam("nombre") String nombre,
            @RequestParam("apellido") String apellido,
            @RequestParam("dni") String dni,
            @RequestParam("contrasena") String contrasena,
            @RequestParam("organizacionId") Long organizacionId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        validarAdministradorGeneral(authentication);

        administradorOrganizacionService.registrarAdministradorOrganizacion(
                nombre,
                apellido,
                dni,
                contrasena,
                organizacionId
        );

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "El administrador de organización fue registrado correctamente."
        );

        return "redirect:/admin-general/administradores-organizacion";
    }
}

