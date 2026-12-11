
package ar.codigomariano.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.codigomariano.ejemplo1.domain.AdministradorGeneral;
import ar.codigomariano.ejemplo1.domain.HistorialPerfilUsuario;
import ar.codigomariano.ejemplo1.domain.TipoGestionInstitucion;
import ar.codigomariano.ejemplo1.domain.Usuario;
import ar.codigomariano.repository.AdministradorGeneralRepository;
import ar.codigomariano.service.ConsultaHistorialPerfilService;
import ar.codigomariano.service.InstitucionService;
import ar.codigomariano.service.PaisService;

@Controller
public class AdministradorGeneralController {

    private final AdministradorGeneralRepository administradorRepository;
    private final PaisService paisService;
    private final InstitucionService institucionService;
    private final ConsultaHistorialPerfilService historialService;

    public AdministradorGeneralController(
            AdministradorGeneralRepository administradorRepository,
            PaisService paisService,
            InstitucionService institucionService,
            ConsultaHistorialPerfilService historialService) {

        this.administradorRepository = administradorRepository;
        this.paisService = paisService;
        this.institucionService = institucionService;
        this.historialService = historialService;
    }

    private AdministradorGeneral validarAdministradorGeneral(
            Authentication authentication) {

        if (authentication == null) {
            throw new AccessDeniedException("Acceso no autorizado.");
        }

        String dni = authentication.getName();

        AdministradorGeneral administrador =
                administradorRepository.findByDni(dni)
                        .orElseThrow(() -> new AccessDeniedException(
                                "No tenés permisos para esta operación."
                        ));

        if (!Usuario.ESTADO_ACTIVO.equals(administrador.getEstado())) {
            throw new AccessDeniedException(
                    "El Administrador General no se encuentra activo."
            );
        }

        return administrador;
    }

    @GetMapping("/admin-general")
    public String mostrarPanel(
            Authentication authentication,
            Model model) {

        AdministradorGeneral administrador =
                validarAdministradorGeneral(authentication);

        model.addAttribute("administrador", administrador);
        model.addAttribute("paises", paisService.listarPaises());
        model.addAttribute(
                "instituciones",
                institucionService.listarInstituciones()
        );
        model.addAttribute(
                "organizaciones",
                institucionService.listarOrganizaciones()
        );

        return "admin-general/inicio";
    }

    @GetMapping("/admin-general/historial")
    public String consultarHistorialGlobal(
            Authentication authentication,
            Model model,

            @RequestParam(name = "institucionId", required = false)
            Long institucionId,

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

        validarAdministradorGeneral(authentication);

        model.addAttribute(
                "instituciones",
                institucionService.listarInstituciones()
        );

        // Inicialmente no se muestran movimientos.
        model.addAttribute("movimientos", List.of());

        // Detecta si el formulario fue enviado.
        boolean buscar =
                institucionId != null
                || (busqueda != null && !busqueda.isBlank())
                || (rol != null && !rol.isBlank())
                || (accion != null && !accion.isBlank())
                || fechaDesde != null
                || fechaHasta != null
                || model.asMap().containsKey("buscar");

        if (buscar) {

            try {

                LocalDateTime desde = fechaDesde != null
                        ? fechaDesde.atStartOfDay()
                        : null;

                LocalDateTime hasta = fechaHasta != null
                        ? fechaHasta.atTime(LocalTime.MAX)
                        : null;

                List<HistorialPerfilUsuario> movimientos =
                        historialService.buscarHistorialGlobal(
                                institucionId,
                                busqueda,
                                rol,
                                accion,
                                desde,
                                hasta
                        );

                model.addAttribute("movimientos", movimientos);

            } catch (IllegalArgumentException e) {

                model.addAttribute("mensajeError", e.getMessage());
            }

        } else {

            model.addAttribute(
                    "mensajeInicial",
                    "Seleccioná los filtros y presioná Buscar para consultar los movimientos."
            );
        }

        model.addAttribute("institucionSeleccionada", institucionId);
        model.addAttribute("busqueda", busqueda);
        model.addAttribute("rolSeleccionado", rol);
        model.addAttribute("accionSeleccionada", accion);
        model.addAttribute("fechaDesde", fechaDesde);
        model.addAttribute("fechaHasta", fechaHasta);

        return "admin-general/historial";
    }

    @PostMapping("/admin-general/instituciones/{id}/suspender")
    public String suspenderInstitucion(
            @PathVariable("id") Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        validarAdministradorGeneral(authentication);

        institucionService.suspenderInstitucion(id);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "La institución fue suspendida correctamente."
        );

        return "redirect:/admin-general";
    }

    @PostMapping("/admin-general/instituciones/{id}/reactivar")
    public String reactivarInstitucion(
            @PathVariable("id") Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        validarAdministradorGeneral(authentication);

        institucionService.reactivarInstitucion(id);

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "La institución fue reactivada correctamente."
        );

        return "redirect:/admin-general";
    }

    @PostMapping("/admin-general/instituciones/registrar")
    public String registrarInstitucion(
            @RequestParam("nombre") String nombre,
            @RequestParam(name = "codigoInstitucional", required = false)
            String codigoInstitucional,
            @RequestParam("tipoGestion") TipoGestionInstitucion tipoGestion,
            @RequestParam("organizacionId") Long organizacionId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        validarAdministradorGeneral(authentication);

        institucionService.registrarInstitucion(
                nombre,
                codigoInstitucional,
                tipoGestion,
                organizacionId
        );

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "La institución fue registrada correctamente."
        );

        return "redirect:/admin-general";
    }

    @PostMapping("/admin-general/instituciones/{id}/actualizar")
    public String actualizarInstitucion(
            @PathVariable("id") Long id,
            @RequestParam("nombre") String nombre,
            @RequestParam(name = "codigoInstitucional", required = false)
            String codigoInstitucional,
            @RequestParam("tipoGestion") TipoGestionInstitucion tipoGestion,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        validarAdministradorGeneral(authentication);

        institucionService.actualizarInstitucion(
                id,
                nombre,
                codigoInstitucional,
                tipoGestion
        );

        redirectAttributes.addFlashAttribute(
                "mensaje",
                "La institución fue actualizada correctamente."
        );

        return "redirect:/admin-general";
    }

    @GetMapping("/admin-general/instituciones/{id}")
    public String consultarInstitucion(
            @PathVariable("id") Long id,
            Authentication authentication,
            Model model) {

        validarAdministradorGeneral(authentication);

        model.addAttribute(
                "institucion",
                institucionService.buscarPorId(id)
        );

        return "admin-general/institucion-detalle";
    }
}


