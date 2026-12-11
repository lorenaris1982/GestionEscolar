
package ar.codigomariano.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

import ar.codigomariano.dto.UsuarioInstitucionalDTO;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.SedeRepository;
import ar.codigomariano.service.ConsultaUsuariosInstitucionalesService;
import ar.codigomariano.service.GestionUsuariosInstitucionalesService;

@Controller
@RequestMapping("/admin-institucional/usuarios")
public class GestionUsuariosInstitucionalesController {

    private final PerfilUsuarioRepository perfilRepository;
    private final SedeRepository sedeRepository;
    private final GestionUsuariosInstitucionalesService gestionService;
    private final ConsultaUsuariosInstitucionalesService consultaService;

    public GestionUsuariosInstitucionalesController(
            PerfilUsuarioRepository perfilRepository,
            SedeRepository sedeRepository,
            GestionUsuariosInstitucionalesService gestionService,
            ConsultaUsuariosInstitucionalesService consultaService) {

        this.perfilRepository = perfilRepository;
        this.sedeRepository = sedeRepository;
        this.gestionService = gestionService;
        this.consultaService = consultaService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String listarUsuarios(
            @RequestParam(name = "busqueda", required = false) String busqueda,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Institucion institucion = perfil.getInstitucion();

        List<Sede> sedes = sedeRepository
                .findByInstitucionId(institucion.getId())
                .stream()
                .filter(Sede::isActiva)
                .toList();

        model.addAttribute("nombreInstitucion", institucion.getNombre());
        model.addAttribute("sedes", sedes);

        List<UsuarioInstitucionalDTO> usuarios =
                (busqueda == null || busqueda.isBlank())
                        ? List.of()
                        : consultaService.buscarUsuarios(
                                institucion.getId(), busqueda);

        model.addAttribute("usuarios", usuarios);
        model.addAttribute(
                "busqueda",
                busqueda != null ? busqueda : "");

        return "admin-institucional/usuarios";
    }

    /**
     * Busca una identidad global por DNI.
     *
     * La persona puede pertenecer a otras instituciones
     * o todavía no tener perfiles en esta institución.
     *
     * La ficha mostrará exclusivamente los perfiles
     * correspondientes a la institución del administrador.
     */
    @GetMapping("/buscar-dni")
    @Transactional(readOnly = true)
    public String buscarIdentidadPorDni(
            @RequestParam("dni") String dni,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            UsuarioInstitucionalDTO usuario =
                    consultaService.buscarIdentidadPorDniEnInstitucion(
                            perfil.getInstitucion().getId(),
                            dni);

            return "redirect:/admin-institucional/usuarios/"
                    + usuario.getIdentidadId();

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/usuarios";
        }
    }

    @GetMapping("/registrar")
    @Transactional(readOnly = true)
    public String mostrarFormularioRegistro(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Institucion institucion = perfil.getInstitucion();

        List<Sede> sedes = sedeRepository
                .findByInstitucionId(institucion.getId())
                .stream()
                .filter(Sede::isActiva)
                .toList();

        model.addAttribute("nombreInstitucion", institucion.getNombre());
        model.addAttribute("sedes", sedes);

        return "admin-institucional/registrar-usuario";
    }

    @PostMapping("/registrar")
    @Transactional
    public String registrarUsuario(
            @RequestParam("nombre") String nombre,
            @RequestParam("apellido") String apellido,
            @RequestParam("dni") String dni,
            @RequestParam("contrasena") String contrasena,
            @RequestParam("rol") String rolTexto,
            @RequestParam(value = "sedeId", required = false) Long sedeId,
            @RequestParam(name = "numeroLegajo", required = false)
                    String numeroLegajo,
            @RequestParam(name = "curso", required = false)
                    String curso,
            @RequestParam(name = "division", required = false)
                    String division,
            @RequestParam(name = "turno", required = false)
                    String turno,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            RolUsuario rol = RolUsuario.valueOf(rolTexto);

            gestionService.registrarUsuario(
                    nombre,
                    apellido,
                    dni,
                    contrasena,
                    rol,
                    perfil.getInstitucion().getId(),
                    sedeId,
                    numeroLegajo,
                    curso,
                    division,
                    turno,
                    authentication.getName(),
                    session.getAttribute("rolSeleccionado").toString()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Usuario registrado correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/usuarios";
    }

    private PerfilUsuario obtenerPerfilInstitucional(
            Authentication authentication,
            HttpSession session) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object perfilIdObj = session.getAttribute("perfilUsuarioId");
        Object institucionIdObj = session.getAttribute("institucionId");
        Object rolObj = session.getAttribute("rolSeleccionado");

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
                || !perfil.getIdentidadUsuario().getDni()
                        .equals(authentication.getName())
                || perfil.getRol()
                        != RolUsuario.ADMINISTRADOR_INSTITUCIONAL
                || perfil.getInstitucion() == null
                || !perfil.getInstitucion().isActiva()
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()
                || !perfil.getInstitucion().getId().equals(institucionId)) {
            return null;
        }

        return perfil;
    }

    @GetMapping("/{identidadId}")
    public String verUsuario(
            @PathVariable("identidadId") Long identidadId,
            Model model,
            RedirectAttributes redirectAttributes,
            HttpSession session,
            Authentication authentication) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            UsuarioInstitucionalDTO usuario =
                    consultaService.consultarUsuario(
                            perfil.getInstitucion().getId(),
                            identidadId);

            model.addAttribute("usuario", usuario);
            model.addAttribute(
                    "nombreInstitucion",
                    perfil.getInstitucion().getNombre());

            List<Sede> sedes = sedeRepository
                    .findByInstitucionId(
                            perfil.getInstitucion().getId())
                    .stream()
                    .filter(Sede::isActiva)
                    .toList();

            model.addAttribute("sedes", sedes);

            return "admin-institucional/detalle-usuario";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());

            return "redirect:/admin-institucional/usuarios";
        }
    }

    @PostMapping("/{identidadId}/perfiles")
    public String asignarPerfil(
            @PathVariable("identidadId") Long identidadId,
            @RequestParam("rol") String rolTexto,
            @RequestParam(value = "sedeId", required = false) Long sedeId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId = perfil.getInstitucion().getId();

        try {
            /*
             * Comprueba que la identidad exista.
             * No exige que ya tenga perfiles en esta institución.
             */
            consultaService.consultarUsuario(
                    institucionId,
                    identidadId);

            RolUsuario rol = RolUsuario.valueOf(rolTexto);

            gestionService.asignarPerfilExistente(
                    identidadId,
                    rol,
                    institucionId,
                    sedeId,
                    authentication.getName(),
                    session.getAttribute("rolSeleccionado").toString()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Perfil asignado o reactivado correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/usuarios/" + identidadId;
    }

    @PostMapping("/{identidadId}/perfiles/{perfilId}/desactivar")
    public String desactivarPerfil(
            @PathVariable("identidadId") Long identidadId,
            @PathVariable("perfilId") Long perfilId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            gestionService.desactivarPerfilInstitucional(
                    identidadId,
                    perfilId,
                    perfil.getInstitucion().getId(),
                    authentication.getName(),
                    session.getAttribute("rolSeleccionado").toString()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El perfil fue desactivado correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/usuarios/" + identidadId;
    }

    @PostMapping("/{identidadId}/perfiles/{perfilId}/reactivar")
    public String reactivarPerfil(
            @PathVariable("identidadId") Long identidadId,
            @PathVariable("perfilId") Long perfilId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario perfil = obtenerPerfilInstitucional(
                authentication, session);

        if (perfil == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            gestionService.reactivarPerfilInstitucional(
                    identidadId,
                    perfilId,
                    perfil.getInstitucion().getId(),
                    authentication.getName(),
                    session.getAttribute("rolSeleccionado").toString()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El perfil fue reactivado correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());
        }

        return "redirect:/admin-institucional/usuarios/" + identidadId;
    }
}
