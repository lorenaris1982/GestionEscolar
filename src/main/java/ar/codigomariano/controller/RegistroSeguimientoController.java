
package ar.codigomariano.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.codigomariano.ejemplo1.domain.DimensionSeguimiento;
import ar.codigomariano.ejemplo1.domain.IntegracionGrupoAcademico;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RegistroSeguimiento;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.TipoRegistroSeguimiento;

import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.RegistroSeguimientoService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/seguimientos")
public class RegistroSeguimientoController {

    private final PerfilUsuarioRepository perfilUsuarioRepository;
    private final RegistroSeguimientoService registroSeguimientoService;

    public RegistroSeguimientoController(
            PerfilUsuarioRepository perfilUsuarioRepository,
            RegistroSeguimientoService registroSeguimientoService) {

        this.perfilUsuarioRepository = perfilUsuarioRepository;
        this.registroSeguimientoService = registroSeguimientoService;
    }

    // =====================================================
    // LISTADO DEL PROFESOR
    // =====================================================

    @GetMapping("/profesor")
    public String listarProfesor(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                RolUsuario.PROFESOR
        );

        if (perfil == null) {
            return "redirect:/seleccionar-perfil";
        }

        List<IntegracionGrupoAcademico> integraciones =
                registroSeguimientoService.listarIntegracionesProfesor(
                        perfil.getId(),
                        perfil.getInstitucion().getId()
                );

        List<RegistroSeguimiento> registros =
                registroSeguimientoService.listarMisRegistros(
                        perfil.getId(),
                        perfil.getInstitucion().getId()
                );

        cargarModeloListado(model, perfil, integraciones, registros, "profesor");

        return "seguimientos/listado";
    }

    // =====================================================
    // LISTADO DEL PRECEPTOR
    // =====================================================

    @GetMapping("/preceptor")
    public String listarPreceptor(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                RolUsuario.PRECEPTOR
        );

        if (perfil == null) {
            return "redirect:/seleccionar-perfil";
        }

        List<IntegracionGrupoAcademico> integraciones =
                registroSeguimientoService.listarIntegracionesPreceptor(
                        perfil.getId(),
                        perfil.getInstitucion().getId()
                );

        List<RegistroSeguimiento> registros =
                registroSeguimientoService.listarMisRegistros(
                        perfil.getId(),
                        perfil.getInstitucion().getId()
                );

        cargarModeloListado(model, perfil, integraciones, registros, "preceptor");

        return "seguimientos/listado";
    }

    // =====================================================
    // FORMULARIO PARA EL PROFESOR
    // =====================================================

    @GetMapping("/profesor/nuevo")
    public String nuevoProfesor(
    		@RequestParam("integracionId") Long integracionId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        return mostrarFormulario(
                integracionId,
                authentication,
                session,
                model,
                redirectAttributes,
                RolUsuario.PROFESOR
        );
    }

    // =====================================================
    // FORMULARIO PARA EL PRECEPTOR
    // =====================================================

    @GetMapping("/preceptor/nuevo")
    public String nuevoPreceptor(
    		@RequestParam("integracionId") Long integracionId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        return mostrarFormulario(
                integracionId,
                authentication,
                session,
                model,
                redirectAttributes,
                RolUsuario.PRECEPTOR
        );
    }

    // =====================================================
    // REGISTRAR SEGUIMIENTO DEL PROFESOR
    // =====================================================

    @PostMapping("/profesor/registrar")
    public String registrarProfesor(
    		@RequestParam("integracionId") Long integracionId,
    		@RequestParam("dimension") DimensionSeguimiento dimension,
    		@RequestParam("tipoRegistro") TipoRegistroSeguimiento tipoRegistro,
    		@RequestParam("descripcion") String descripcion,
    		@RequestParam("fecha") LocalDate fecha,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return guardarSeguimiento(
                integracionId,
                dimension,
                tipoRegistro,
                descripcion,
                fecha,
                authentication,
                session,
                redirectAttributes,
                RolUsuario.PROFESOR
        );
    }

    // =====================================================
    // REGISTRAR SEGUIMIENTO DEL PRECEPTOR
    // =====================================================

    @PostMapping("/preceptor/registrar")
    public String registrarPreceptor(
    		@RequestParam("integracionId") Long integracionId,
    		@RequestParam("dimension") DimensionSeguimiento dimension,
    		@RequestParam("tipoRegistro") TipoRegistroSeguimiento tipoRegistro,
    		@RequestParam("descripcion") String descripcion,
    		@RequestParam("fecha") LocalDate fecha,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        return guardarSeguimiento(
                integracionId,
                dimension,
                tipoRegistro,
                descripcion,
                fecha,
                authentication,
                session,
                redirectAttributes,
                RolUsuario.PRECEPTOR
        );
    }

    // =====================================================
    // MOSTRAR FORMULARIO
    // =====================================================

    private String mostrarFormulario(
            Long integracionId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes,
            RolUsuario rolEsperado) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                rolEsperado
        );

        if (perfil == null) {
            return "redirect:/seleccionar-perfil";
        }

        List<IntegracionGrupoAcademico> integraciones =
                obtenerIntegraciones(perfil, rolEsperado);

        IntegracionGrupoAcademico integracionSeleccionada =
                integraciones.stream()
                        .filter(i -> i.getId().equals(integracionId))
                        .findFirst()
                        .orElse(null);

        if (integracionSeleccionada == null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "No tenés autorización para registrar seguimientos en ese grupo."
            );

            return redireccionListado(rolEsperado);
        }

        model.addAttribute("perfil", perfil);
        model.addAttribute("institucion", perfil.getInstitucion());
        model.addAttribute("integracion", integracionSeleccionada);
        model.addAttribute("dimensiones", DimensionSeguimiento.values());
        model.addAttribute("tiposRegistro", TipoRegistroSeguimiento.values());
        model.addAttribute("fechaActual", LocalDate.now());
        model.addAttribute("rolVista", rolEsperado.name().toLowerCase());

        return "seguimientos/formulario";
    }

    // =====================================================
    // GUARDAR SEGUIMIENTO
    // =====================================================

    private String guardarSeguimiento(
            Long integracionId,
            DimensionSeguimiento dimension,
            TipoRegistroSeguimiento tipoRegistro,
            String descripcion,
            LocalDate fecha,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            RolUsuario rolEsperado) {

        PerfilUsuario perfil = obtenerPerfilAutorizado(
                authentication,
                session,
                rolEsperado
        );

        if (perfil == null) {
            return "redirect:/seleccionar-perfil";
        }

        try {

            registroSeguimientoService.registrar(
                    integracionId,
                    perfil.getId(),
                    perfil.getInstitucion().getId(),
                    dimension,
                    tipoRegistro,
                    descripcion,
                    fecha
            );

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "El seguimiento se registró correctamente."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return redireccionListado(rolEsperado);
        }

        return redireccionListado(rolEsperado);
    }

    // =====================================================
    // OBTENER INTEGRACIONES SEGÚN EL ROL
    // =====================================================

    private List<IntegracionGrupoAcademico> obtenerIntegraciones(
            PerfilUsuario perfil,
            RolUsuario rol) {

        if (rol == RolUsuario.PROFESOR) {
            return registroSeguimientoService.listarIntegracionesProfesor(
                    perfil.getId(),
                    perfil.getInstitucion().getId()
            );
        }

        return registroSeguimientoService.listarIntegracionesPreceptor(
                perfil.getId(),
                perfil.getInstitucion().getId()
        );
    }

    // =====================================================
    // CARGAR MODELO DEL LISTADO
    // =====================================================

    private void cargarModeloListado(
            Model model,
            PerfilUsuario perfil,
            List<IntegracionGrupoAcademico> integraciones,
            List<RegistroSeguimiento> registros,
            String rolVista) {

        model.addAttribute("perfil", perfil);
        model.addAttribute("institucion", perfil.getInstitucion());
        model.addAttribute("integraciones", integraciones);
        model.addAttribute("registros", registros);
        model.addAttribute("rolVista", rolVista);
    }

    // =====================================================
    // VALIDAR PERFIL, SESIÓN Y AUTENTICACIÓN
    // =====================================================

    private PerfilUsuario obtenerPerfilAutorizado(
            Authentication authentication,
            HttpSession session,
            RolUsuario rolEsperado) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null) {

            return null;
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

            return null;
        }

        PerfilUsuario perfil = perfilUsuarioRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElse(null);

        if (perfil == null
                || !perfil.isActivo()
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
            return null;
        }

        return perfil;
    }

    // =====================================================
    // RUTA DE REGRESO
    // =====================================================

    private String redireccionListado(RolUsuario rol) {

        if (rol == RolUsuario.PROFESOR) {
            return "redirect:/seguimientos/profesor";
        }

        return "redirect:/seguimientos/preceptor";
    }
}
