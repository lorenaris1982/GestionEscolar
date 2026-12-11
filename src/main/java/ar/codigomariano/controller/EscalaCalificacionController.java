
package ar.codigomariano.controller;

import java.math.BigDecimal;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

import ar.codigomariano.ejemplo1.domain.ConfiguracionEvaluacion;
import ar.codigomariano.ejemplo1.domain.EscalaCalificacion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.ConfiguracionEvaluacionRepository;
import ar.codigomariano.repository.EscalaCalificacionRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.EscalaCalificacionService;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

import ar.codigomariano.ejemplo1.domain.NivelEducativo;
import ar.codigomariano.ejemplo1.domain.TipoEscalaCalificacion;
import ar.codigomariano.service.ConfiguracionEvaluacionService;

@Controller
@RequestMapping("/admin-institucional/escalas-calificacion")
public class EscalaCalificacionController {

    private final PerfilUsuarioRepository perfilRepository;
    private final ConfiguracionEvaluacionRepository configuracionRepository;
    private final EscalaCalificacionRepository escalaRepository;
    private final EscalaCalificacionService escalaService;
    private final ConfiguracionEvaluacionService configuracionService;

    public EscalaCalificacionController(
            PerfilUsuarioRepository perfilRepository,
            ConfiguracionEvaluacionRepository configuracionRepository,
            EscalaCalificacionRepository escalaRepository,
            EscalaCalificacionService escalaService,
            ConfiguracionEvaluacionService configuracionService) {

        this.perfilRepository = perfilRepository;
        this.configuracionRepository = configuracionRepository;
        this.escalaRepository = escalaRepository;
        this.escalaService = escalaService;
        this.configuracionService = configuracionService;
    }

    // =====================================================
    // LISTAR CONFIGURACIONES DE EVALUACIÓN
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listarConfiguraciones(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        model.addAttribute(
                "nombreInstitucion",
                perfil.getInstitucion().getNombre());

        model.addAttribute(
                "configuraciones",
                configuracionService.listarTodas(institucionId));

        return "admin-institucional/escalas-calificacion";
    }

    // =====================================================
    // LISTAR ESCALAS DE UNA CONFIGURACIÓN
    // =====================================================

    @GetMapping("/{configuracionId}")
    @Transactional(readOnly = true)
    public String listarEscalas(
            @PathVariable("configuracionId") Long configuracionId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {

            model.addAttribute(
                    "configuracion",
                    obtenerConfiguracion(
                            configuracionId, institucionId));

            model.addAttribute(
                    "escalas",
                    escalaService.listarEscalas(
                            configuracionId, institucionId));

            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre());

            return "admin-institucional/listado-escalas";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/escalas-calificacion";
        }
    }

    // =====================================================
    // REGISTRAR ESCALA
    // =====================================================

    @PostMapping("/{configuracionId}/registrar")
    public String registrarEscala(
    		@PathVariable("configuracionId") Long configuracionId,
            @RequestParam("nombre") String nombre,
            @RequestParam(name = "descripcion", required = false)
                    String descripcion,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            escalaService.crearEscala(
                    configuracionId,
                    nombre,
                    descripcion,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La escala de calificación se creó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/escalas-calificacion/"
                + configuracionId;
    }

    // =====================================================
    // LISTAR VALORES DE UNA ESCALA
    // =====================================================

    @GetMapping("/{configuracionId}/{escalaId}")
    @Transactional(readOnly = true)
    public String listarValores(
    		@PathVariable("configuracionId") Long configuracionId,
    		@PathVariable("escalaId") Long escalaId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {

            ConfiguracionEvaluacion configuracion =
                    obtenerConfiguracion(
                            configuracionId, institucionId);

            // El servicio verifica el ámbito institucional
            // antes de devolver los valores.
            model.addAttribute(
                    "valores",
                    escalaService.listarValores(
                            escalaId, institucionId));

            EscalaCalificacion escala = escalaRepository
                    .findByIdAndConfiguracionEvaluacionId(
                            escalaId, configuracionId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "La escala no pertenece a esta configuración."));

            model.addAttribute("configuracion", configuracion);
            model.addAttribute("escala", escala);
            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre());

            return "admin-institucional/valores-escala";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/escalas-calificacion/"
                    + configuracionId;
        }
    }

    // =====================================================
    // AGREGAR VALOR A UNA ESCALA
    // =====================================================

    @PostMapping("/{configuracionId}/{escalaId}/valores/registrar")
    public String agregarValor(
    		@PathVariable("configuracionId") Long configuracionId,
            @PathVariable("escalaId") Long escalaId,
            @RequestParam("codigo") String codigo,
            @RequestParam("descripcion") String descripcion,
            @RequestParam(name = "valorMinimo", required = false)
                    BigDecimal valorMinimo,
            @RequestParam(name = "valorMaximo", required = false)
                    BigDecimal valorMaximo,
            @RequestParam(name = "valorNumerico", required = false)
                    BigDecimal valorNumerico,
            @RequestParam("aprobado") boolean aprobado,
            @RequestParam("ordenVisualizacion")
                    Integer ordenVisualizacion,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            escalaService.agregarValor(
                    escalaId,
                    codigo,
                    descripcion,
                    valorMinimo,
                    valorMaximo,
                    valorNumerico,
                    aprobado,
                    ordenVisualizacion,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El valor se agregó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/escalas-calificacion/"
                + configuracionId + "/" + escalaId;
    }
    

    // =====================================================
    // EDITAR VALOR
    // =====================================================

    @PostMapping("/{configuracionId}/{escalaId}/valores/{valorId}/editar")
    public String editarValor(

            @PathVariable("configuracionId") Long configuracionId,

            @PathVariable("escalaId") Long escalaId,

            @PathVariable("valorId") Long valorId,

            @RequestParam("codigo") String codigo,

            @RequestParam("descripcion") String descripcion,

            @RequestParam(name = "valorMinimo", required = false)
                    BigDecimal valorMinimo,

            @RequestParam(name = "valorMaximo", required = false)
                    BigDecimal valorMaximo,

            @RequestParam(name = "valorNumerico", required = false)
                    BigDecimal valorNumerico,

            @RequestParam("aprobado") boolean aprobado,

            @RequestParam("ordenVisualizacion")
                    Integer ordenVisualizacion,

            Authentication authentication,

            HttpSession session,

            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            escalaService.editarValor(
                    valorId,
                    escalaId,
                    codigo,
                    descripcion,
                    valorMinimo,
                    valorMaximo,
                    valorNumerico,
                    aprobado,
                    ordenVisualizacion,
                    perfil.getInstitucion().getId()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El valor se modificó correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/admin-institucional/escalas-calificacion/"
                + configuracionId + "/" + escalaId;
    }


    // =====================================================
    // DESACTIVAR VALOR
    // =====================================================

    @PostMapping("/{configuracionId}/{escalaId}/valores/"
            + "{valorId}/desactivar")
    public String desactivarValor(
    		@PathVariable("configuracionId") Long configuracionId,
    		@PathVariable("escalaId") Long escalaId,
    		@PathVariable("valorId") Long valorId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            escalaService.desactivarValor(
                    valorId,
                    escalaId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El valor se desactivó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/escalas-calificacion/"
                + configuracionId + "/" + escalaId;
    }

    // =====================================================
    // REACTIVAR VALOR
    // =====================================================

    @PostMapping("/{configuracionId}/{escalaId}/valores/"
            + "{valorId}/reactivar")
    public String reactivarValor(
    		@PathVariable("configuracionId") Long configuracionId,
    		@PathVariable("escalaId") Long escalaId,
    		@PathVariable("valorId") Long valorId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            escalaService.reactivarValor(
                    valorId,
                    escalaId,
                    perfil.getInstitucion().getId());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El valor se reactivó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/escalas-calificacion/"
                + configuracionId + "/" + escalaId;
    }

    // =====================================================
    // OBTENER CONFIGURACIÓN DENTRO DE LA INSTITUCIÓN
    // =====================================================
    

 // =====================================================
 // MOSTRAR FORMULARIO DE NUEVA CONFIGURACIÓN
 // =====================================================

 @GetMapping("/nueva")
 public String mostrarFormularioNuevaConfiguracion(
         Authentication authentication,
         HttpSession session,
         Model model) {

     PerfilUsuario perfil = obtenerPerfilInstitucional(
             authentication, session);

     if (perfil == null) {
         return "redirect:/acceso-denegado";
     }

     model.addAttribute("nombreInstitucion",
             perfil.getInstitucion().getNombre());

     model.addAttribute("nivelesEducativos",
             NivelEducativo.values());

     model.addAttribute("tiposEscala",
             TipoEscalaCalificacion.values());

     return "admin-institucional/formulario-configuracion-evaluacion";
 }


 // =====================================================
 // REGISTRAR CONFIGURACIÓN
 // =====================================================

 @PostMapping("/registrar")
 public String registrarConfiguracion(
         @RequestParam("nivelEducativo")
                 NivelEducativo nivelEducativo,

         @RequestParam("nombre")
                 String nombre,

         @RequestParam("tipoEscala")
                 TipoEscalaCalificacion tipoEscala,

         @RequestParam(name = "notaMinima", required = false)
                 BigDecimal notaMinima,

         @RequestParam(name = "notaMaxima", required = false)
                 BigDecimal notaMaxima,

         @RequestParam(name = "notaAprobacion", required = false)
                 BigDecimal notaAprobacion,

         @RequestParam(name = "permiteDecimales",
                 defaultValue = "false")
                 boolean permiteDecimales,

         @RequestParam("fechaVigenciaDesde")
                 @DateTimeFormat(iso = ISO.DATE)
                 LocalDate fechaVigenciaDesde,

         @RequestParam(name = "fechaVigenciaHasta",
                 required = false)
                 @DateTimeFormat(iso = ISO.DATE)
                 LocalDate fechaVigenciaHasta,

         Authentication authentication,
         HttpSession session,
         RedirectAttributes redirectAttributes) {

     PerfilUsuario perfil = obtenerPerfilInstitucional(
             authentication, session);

     if (perfil == null) {
         return "redirect:/acceso-denegado";
     }

     try {

         configuracionService.registrarConfiguracion(
                 nivelEducativo,
                 nombre,
                 tipoEscala,
                 notaMinima,
                 notaMaxima,
                 notaAprobacion,
                 permiteDecimales,
                 fechaVigenciaDesde,
                 fechaVigenciaHasta,
                 perfil.getInstitucion().getId()
         );

         redirectAttributes.addFlashAttribute(
                 "mensajeExito",
                 "La configuración de evaluación se registró correctamente."
         );

     } catch (IllegalArgumentException e) {

         redirectAttributes.addFlashAttribute(
                 "mensajeError",
                 e.getMessage()
         );

         return "redirect:/admin-institucional/escalas-calificacion/nueva";
     }

     return "redirect:/admin-institucional/escalas-calificacion";
 }


 // =====================================================
 // DESACTIVAR CONFIGURACIÓN
 // =====================================================

 @PostMapping("/{configuracionId}/desactivar")
 public String desactivarConfiguracion(
		 @PathVariable("configuracionId") Long configuracionId,
         Authentication authentication,
         HttpSession session,
         RedirectAttributes redirectAttributes) {

     PerfilUsuario perfil = obtenerPerfilInstitucional(
             authentication, session);

     if (perfil == null) {
         return "redirect:/acceso-denegado";
     }

     try {

         configuracionService.desactivarConfiguracion(
                 configuracionId,
                 perfil.getInstitucion().getId()
         );

         redirectAttributes.addFlashAttribute(
                 "mensajeExito",
                 "La configuración se desactivó correctamente."
         );

     } catch (IllegalArgumentException e) {

         redirectAttributes.addFlashAttribute(
                 "mensajeError",
                 e.getMessage()
         );
     }

     return "redirect:/admin-institucional/escalas-calificacion";
 }


 // =====================================================
 // REACTIVAR CONFIGURACIÓN
 // =====================================================

 @PostMapping("/{configuracionId}/reactivar")
 public String reactivarConfiguracion(
		 @PathVariable("configuracionId") Long configuracionId,
         Authentication authentication,
         HttpSession session,
         RedirectAttributes redirectAttributes) {

     PerfilUsuario perfil = obtenerPerfilInstitucional(
             authentication, session);

     if (perfil == null) {
         return "redirect:/acceso-denegado";
     }

     try {

         configuracionService.reactivarConfiguracion(
                 configuracionId,
                 perfil.getInstitucion().getId()
         );

         redirectAttributes.addFlashAttribute(
                 "mensajeExito",
                 "La configuración se reactivó correctamente."
         );

     } catch (IllegalArgumentException e) {

         redirectAttributes.addFlashAttribute(
                 "mensajeError",
                 e.getMessage()
         );
     }

     return "redirect:/admin-institucional/escalas-calificacion";
 }


    private ConfiguracionEvaluacion obtenerConfiguracion(
            Long configuracionId,
            Long institucionId) {

        return configuracionRepository.findById(configuracionId)
                .filter(configuracion ->
                        configuracion.getInstitucion() != null
                        && configuracion.getInstitucion().getId()
                                .equals(institucionId)
                        && configuracion.isActiva()
                        && configuracion.getInstitucion().isActiva())
                .orElseThrow(() -> new IllegalArgumentException(
                        "La configuración no existe, está inactiva "
                        + "o no pertenece a tu institución."));
    }

    // =====================================================
    // VALIDAR PERFIL DEL ADMINISTRADOR INSTITUCIONAL
    // =====================================================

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
                || perfil.getIdentidadUsuario() == null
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
