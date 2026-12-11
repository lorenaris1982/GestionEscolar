
package ar.codigomariano.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.codigomariano.ejemplo1.domain.InformePedagogico;
import ar.codigomariano.ejemplo1.domain.Inscripcion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RegistroSeguimiento;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.InformePedagogicoService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/informes-pedagogicos")
public class InformePedagogicoController {

    private final InformePedagogicoService informeService;
    private final PerfilUsuarioRepository perfilUsuarioRepository;

    public InformePedagogicoController(
            InformePedagogicoService informeService,
            PerfilUsuarioRepository perfilUsuarioRepository) {

        this.informeService = informeService;
        this.perfilUsuarioRepository = perfilUsuarioRepository;
    }

    /**
     * Panel del profesor.
     */
    @GetMapping("/profesor")
    public String mostrarPanelProfesor(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                RolUsuario.PROFESOR
        );

        Long institucionId = perfil.getInstitucion().getId();

        List<Inscripcion> inscripciones =
                informeService.listarInscripcionesHabilitadas(
                        perfil.getId(),
                        institucionId
                );

        List<InformePedagogico> informes =
                informeService.listarInformesDelProfesor(
                        perfil.getId(),
                        institucionId
                );

        model.addAttribute("perfil", perfil);
        model.addAttribute("inscripciones", inscripciones);
        model.addAttribute("informes", informes);

        return "profesor/informes-pedagogicos";
    }

    /**
     * Formulario para elaborar un informe.
     */
    @GetMapping("/profesor/crear")
    public String mostrarFormularioCrear(
            @RequestParam("inscripcionId") Long inscripcionId,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                RolUsuario.PROFESOR
        );

        List<Inscripcion> inscripciones =
                informeService.listarInscripcionesHabilitadas(
                        perfil.getId(),
                        perfil.getInstitucion().getId()
                );

        Inscripcion inscripcion = inscripciones.stream()
                .filter(i -> i.getId().equals(inscripcionId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No tenés autorización para elaborar un informe sobre esta inscripción."
                ));

        model.addAttribute("perfil", perfil);
        model.addAttribute("inscripcion", inscripcion);
        model.addAttribute("modoEdicion", false);

        return "profesor/crear-informe-pedagogico";
    }

    /**
     * Guarda un nuevo informe como BORRADOR.
     */
    @PostMapping("/profesor/crear")
    public String crearInforme(
            @RequestParam("inscripcionId") Long inscripcionId,
            @RequestParam("titulo") String titulo,
            @RequestParam("fechaDesde")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,
            @RequestParam("fechaHasta")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta,
            @RequestParam(value = "fortalezas", required = false)
            String fortalezas,
            @RequestParam(value = "avances", required = false)
            String avances,
            @RequestParam(value = "aspectosAcompanamiento", required = false)
            String aspectosAcompanamiento,
            @RequestParam(value = "conclusiones", required = false)
            String conclusiones,
            @RequestParam(value = "recomendaciones", required = false)
            String recomendaciones,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            PerfilUsuario perfil = obtenerPerfilAutorizado(
                    authentication,
                    session,
                    RolUsuario.PROFESOR
            );

            informeService.crearBorrador(
                    inscripcionId,
                    perfil.getId(),
                    perfil.getInstitucion().getId(),
                    titulo,
                    fechaDesde,
                    fechaHasta,
                    fortalezas,
                    avances,
                    aspectosAcompanamiento,
                    conclusiones,
                    recomendaciones
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El informe pedagógico se guardó correctamente como borrador."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );

            redirectAttributes.addAttribute(
                    "inscripcionId",
                    inscripcionId
            );

            return "redirect:/informes-pedagogicos/profesor/crear";
        }

        return "redirect:/informes-pedagogicos/profesor";
    }

    /**
     * Envía un informe a revisión.
     */
    @PostMapping("/profesor/enviar-revision")
    public String enviarARevision(
            @RequestParam("informeId") Long informeId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            PerfilUsuario perfil = obtenerPerfilAutorizado(
                    authentication,
                    session,
                    RolUsuario.PROFESOR
            );

            informeService.enviarARevision(
                    informeId,
                    perfil.getId(),
                    perfil.getInstitucion().getId()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El informe fue enviado a revisión."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/informes-pedagogicos/profesor";
    }

    /**
     * Abre el formulario para corregir un informe devuelto.
     */
    @GetMapping("/profesor/editar")
    public String mostrarFormularioEdicion(
            @RequestParam("informeId") Long informeId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            PerfilUsuario perfil = obtenerPerfilAutorizado(
                    authentication, session, RolUsuario.PROFESOR);
            InformePedagogico informe = informeService.obtenerInformeDevueltoParaEditar(
                    informeId, perfil.getId(), perfil.getInstitucion().getId());
            model.addAttribute("perfil", perfil);
            model.addAttribute("informe", informe);
            model.addAttribute("inscripcion", informe.getInscripcion());
            model.addAttribute("modoEdicion", true);
            return "profesor/crear-informe-pedagogico";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/informes-pedagogicos/profesor";
        }
    }

    /**
     * Guarda las correcciones del informe devuelto.
     * Se modifica el mismo informe, no se crea uno nuevo.
     */
    @PostMapping("/profesor/editar")
    public String editarInformeDevuelto(
            @RequestParam("informeId") Long informeId,
            @RequestParam("titulo") String titulo,
            @RequestParam("fechaDesde")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,
            @RequestParam("fechaHasta")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta,
            @RequestParam(value = "fortalezas", required = false)
            String fortalezas,
            @RequestParam(value = "avances", required = false)
            String avances,
            @RequestParam(value = "aspectosAcompanamiento", required = false)
            String aspectosAcompanamiento,
            @RequestParam(value = "conclusiones", required = false)
            String conclusiones,
            @RequestParam(value = "recomendaciones", required = false)
            String recomendaciones,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            PerfilUsuario perfil = obtenerPerfilAutorizado(
                    authentication,
                    session,
                    RolUsuario.PROFESOR
            );

            informeService.editarInformeDevuelto(
                    informeId,
                    perfil.getId(),
                    perfil.getInstitucion().getId(),
                    titulo,
                    fechaDesde,
                    fechaHasta,
                    fortalezas,
                    avances,
                    aspectosAcompanamiento,
                    conclusiones,
                    recomendaciones
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Las correcciones se guardaron correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/informes-pedagogicos/profesor";
    }

    /**
     * Reenvía el informe corregido a revisión.
     */
    @PostMapping("/profesor/reenviar-revision")
    public String reenviarARevision(
            @RequestParam("informeId") Long informeId,
            @RequestParam(value = "observaciones", required = false)
            String observaciones,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            PerfilUsuario perfil = obtenerPerfilAutorizado(
                    authentication,
                    session,
                    RolUsuario.PROFESOR
            );

            informeService.reenviarARevision(
                    informeId,
                    perfil.getId(),
                    perfil.getInstitucion().getId(),
                    observaciones
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El informe corregido fue enviado nuevamente a revisión."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/informes-pedagogicos/profesor";
    }

    /**
     * Panel del Directivo.
     */
    @GetMapping("/directivo")
    public String mostrarPanelDirectivo(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                RolUsuario.DIRECTIVO
        );

        List<InformePedagogico> informes =
                informeService.listarPorInstitucion(
                        perfil.getId(),
                        perfil.getInstitucion().getId()
                );

        model.addAttribute("perfil", perfil);
        model.addAttribute("informes", informes);

        return "directivo/informes-pedagogicos";
    }

    /**
     * Consulta los antecedentes del informe desde el perfil Directivo.
     */
    @GetMapping("/directivo/antecedentes")
    public String consultarAntecedentesDirectivo(
            @RequestParam("informeId") Long informeId,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                RolUsuario.DIRECTIVO
        );

        List<RegistroSeguimiento> antecedentes =
                informeService.obtenerAntecedentes(
                        informeId,
                        perfil.getId(),
                        perfil.getInstitucion().getId()
                );

        model.addAttribute("perfil", perfil);
        model.addAttribute("informeId", informeId);
        model.addAttribute("antecedentes", antecedentes);

        return "directivo/antecedentes-informe";
    }

    /**
     * Consulta los antecedentes desde el perfil Profesor.
     */
    @GetMapping("/profesor/antecedentes")
    public String consultarAntecedentesProfesor(
            @RequestParam("informeId") Long informeId,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                RolUsuario.PROFESOR
        );

        List<RegistroSeguimiento> antecedentes =
                informeService.obtenerAntecedentes(
                        informeId,
                        perfil.getId(),
                        perfil.getInstitucion().getId()
                );

        model.addAttribute("perfil", perfil);
        model.addAttribute("informeId", informeId);
        model.addAttribute("antecedentes", antecedentes);

        return "profesor/antecedentes-informe";
    }

    /**
     * Aprueba un informe EN_REVISION.
     */
    @PostMapping("/directivo/aprobar")
    public String aprobarInforme(
            @RequestParam("informeId") Long informeId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            PerfilUsuario perfil = obtenerPerfilAutorizado(
                    authentication,
                    session,
                    RolUsuario.DIRECTIVO
            );

            informeService.aprobarInforme(
                    informeId,
                    perfil.getId(),
                    perfil.getInstitucion().getId()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El informe pedagógico fue aprobado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/informes-pedagogicos/directivo";
    }

    /**
     * Devuelve un informe al profesor con observaciones obligatorias.
     */
    @PostMapping("/directivo/devolver")
    public String devolverInforme(
            @RequestParam("informeId") Long informeId,
            @RequestParam("observaciones") String observaciones,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            PerfilUsuario perfil = obtenerPerfilAutorizado(
                    authentication,
                    session,
                    RolUsuario.DIRECTIVO
            );

            informeService.devolverInforme(
                    informeId,
                    perfil.getId(),
                    perfil.getInstitucion().getId(),
                    observaciones
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El informe fue devuelto al profesor para su corrección."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/informes-pedagogicos/directivo";
    }

    /**
     * Registra la entrega de un informe aprobado.
     */
    @PostMapping("/directivo/entregar")
    public String entregarInforme(
            @RequestParam("informeId") Long informeId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            PerfilUsuario perfil = obtenerPerfilAutorizado(
                    authentication,
                    session,
                    RolUsuario.DIRECTIVO
            );

            informeService.entregarInforme(
                    informeId,
                    perfil.getId(),
                    perfil.getInstitucion().getId()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El informe pedagógico fue entregado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        return "redirect:/informes-pedagogicos/directivo";
    }

    /**
     * Valida y consulta el historial de devoluciones y reenvíos.
     */
    @GetMapping("/profesor/historial")
    public String consultarHistorialProfesor(
            @RequestParam("informeId") Long informeId,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                RolUsuario.PROFESOR
        );

        model.addAttribute("perfil", perfil);
        model.addAttribute("informeId", informeId);
        model.addAttribute(
                "historial",
                informeService.listarHistorial(
                        informeId,
                        perfil.getId(),
                        perfil.getInstitucion().getId()
                )
        );

        return "profesor/historial-informe-pedagogico";
    }

    @GetMapping("/directivo/historial")
    public String consultarHistorialDirectivo(
            @RequestParam("informeId") Long informeId,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                RolUsuario.DIRECTIVO
        );

        model.addAttribute("perfil", perfil);
        model.addAttribute("informeId", informeId);
        model.addAttribute(
                "historial",
                informeService.listarHistorial(
                        informeId,
                        perfil.getId(),
                        perfil.getInstitucion().getId()
                )
        );

        return "directivo/historial-informe-pedagogico";
    }
    
    /**
     * Permite al Directivo consultar el contenido completo
     * de un informe de su institución.
     */
    @GetMapping("/directivo/ver")
    public String verInformeDirectivo(
            @RequestParam("informeId") Long informeId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            PerfilUsuario perfil = obtenerPerfilAutorizado(
                    authentication,
                    session,
                    RolUsuario.DIRECTIVO
            );

            InformePedagogico informe =
                    informeService.obtenerInformeParaConsultar(
                            informeId,
                            perfil.getId(),
                            perfil.getInstitucion().getId()
                    );

            model.addAttribute("perfil", perfil);
            model.addAttribute("informe", informe);

            return "directivo/ver-informe-pedagogico";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );

            return "redirect:/informes-pedagogicos/directivo";
        }
    }

    /**
     * Valida el perfil seleccionado en la sesión,
     * el usuario autenticado y su ámbito institucional.
     */
    private PerfilUsuario obtenerPerfilAutorizado(
            Authentication authentication,
            HttpSession session,
            RolUsuario rolEsperado) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new IllegalArgumentException(
                    "La sesión no es válida."
            );
        }

        Long perfilUsuarioId =
                (Long) session.getAttribute("perfilUsuarioId");

        Long institucionId =
                (Long) session.getAttribute("institucionId");

        String rolSeleccionado =
                (String) session.getAttribute("rolSeleccionado");

        if (perfilUsuarioId == null
                || institucionId == null
                || !rolEsperado.name().equals(rolSeleccionado)) {

            throw new IllegalArgumentException(
                    "No tenés un perfil autorizado para acceder a esta sección."
            );
        }

        PerfilUsuario perfil = perfilUsuarioRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil seleccionado."
                ));

        if (!perfil.isActivo()
                || perfil.getRol() != rolEsperado
                || perfil.getIdentidadUsuario() == null
                || !perfil.getIdentidadUsuario().getDni()
                        .equals(authentication.getName())
                || perfil.getInstitucion() == null
                || !perfil.getInstitucion().isActiva()
                || !perfil.getInstitucion().getId().equals(institucionId)
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()) {

            session.invalidate();

            throw new IllegalArgumentException(
                    "El perfil no tiene autorización para acceder a esta sección."
            );
        }

        return perfil;
    }
}


