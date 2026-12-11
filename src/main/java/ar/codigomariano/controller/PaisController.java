package ar.codigomariano.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.codigomariano.ejemplo1.domain.AdministradorGeneral;
import ar.codigomariano.ejemplo1.domain.Usuario;
import ar.codigomariano.repository.AdministradorGeneralRepository;
import ar.codigomariano.service.PaisService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PaisController {

    private final PaisService paisService;
    private final AdministradorGeneralRepository administradorRepository;

    public PaisController(
            PaisService paisService,
            AdministradorGeneralRepository administradorRepository) {

        this.paisService = paisService;
        this.administradorRepository = administradorRepository;
    }

    @PostMapping("/admin-general/paises/{paisId}/habilitar")
    public String habilitarPais(
            @PathVariable Long paisId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        obtenerAdministradorActivo(authentication);

        paisService.habilitarPais(paisId);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "El país fue habilitado correctamente."
        );

        return "redirect:/admin-general";
    }

    private AdministradorGeneral obtenerAdministradorActivo(
            Authentication authentication) {

        String dni = authentication.getName();

        AdministradorGeneral administrador =
                administradorRepository.findByDni(dni)
                        .orElseThrow(() -> new AccessDeniedException(
                                "No tenés permisos para realizar esta operación."
                        ));

        if (!Usuario.ESTADO_ACTIVO.equals(administrador.getEstado())) {
            throw new AccessDeniedException(
                    "El Administrador General no se encuentra activo."
            );
        }

        return administrador;
    }
    
    @GetMapping("/admin-general/paises")
    public String listarPaises(
            Authentication authentication,
            Model model) {

        obtenerAdministradorActivo(authentication);

        model.addAttribute("paises", paisService.listarPaises());

        return "admin-general/paises";
    }
}