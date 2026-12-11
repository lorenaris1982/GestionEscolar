
package ar.codigomariano.controller;

import java.util.List;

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

import ar.codigomariano.dto.UsuarioInstitucionalDTO;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.ConsultaUsuariosInstitucionalesService;
import ar.codigomariano.service.GestionUsuariosSedeService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-sede/usuarios")
public class AdministradorSedeUsuariosController {

    private final PerfilUsuarioRepository perfilRepository;
    private final ConsultaUsuariosInstitucionalesService consultaService;
    private final GestionUsuariosSedeService gestionService;

    public AdministradorSedeUsuariosController(
            PerfilUsuarioRepository perfilRepository,
            ConsultaUsuariosInstitucionalesService consultaService,
            GestionUsuariosSedeService gestionService) {

        this.perfilRepository = perfilRepository;
        this.consultaService = consultaService;
        this.gestionService = gestionService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public String listarUsuarios(
            @RequestParam(name = "busqueda", required = false) String busqueda,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario administrador = obtenerPerfilSede(
                authentication, session);

        if (administrador == null) {
            return "redirect:/acceso-denegado";
        }

        Long sedeId = administrador.getSede().getId();

        List<UsuarioInstitucionalDTO> usuarios =
                (busqueda == null || busqueda.isBlank())
                        ? consultaService.listarUsuariosPorSede(sedeId)
                        : consultaService.buscarUsuariosPorSede(
                                sedeId, busqueda);

        agregarDatosContexto(model, administrador);
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("busqueda",
                busqueda != null ? busqueda : "");

        return "admin-sede/usuarios";
    }

    @GetMapping("/registrar")
    @Transactional(readOnly = true)
    public String mostrarFormularioRegistro(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario administrador = obtenerPerfilSede(
                authentication, session);

        if (administrador == null) {
            return "redirect:/acceso-denegado";
        }

        agregarDatosContexto(model, administrador);

        return "admin-sede/registrar-usuario";
    }

    @PostMapping("/registrar")
   
    public String registrarUsuario(
            @RequestParam("nombre") String nombre,
            @RequestParam("apellido") String apellido,
            @RequestParam("dni") String dni,
            @RequestParam("contrasena") String contrasena,
            @RequestParam("rol") String rolTexto,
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

        PerfilUsuario administrador = obtenerPerfilSede(
                authentication, session);

        if (administrador == null) {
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
                    administrador.getInstitucion().getId(),
                    administrador.getSede().getId(),
                    numeroLegajo,
                    curso,
                    division,
                    turno,
                    authentication.getName(),
                    administrador.getRol().name());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Usuario registrado correctamente.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError", e.getMessage());
            return "redirect:/admin-sede/usuarios/registrar";
        }

        return "redirect:/admin-sede/usuarios";
    }
    

@GetMapping("/buscar-dni")
@Transactional(readOnly = true)
public String buscarIdentidadPorDni(
        @RequestParam(name = "dni") String dni,
        Authentication authentication,
        HttpSession session,
        Model model,
        RedirectAttributes redirectAttributes) {

    PerfilUsuario administrador = obtenerPerfilSede(
            authentication, session);

    if (administrador == null) {
        return "redirect:/acceso-denegado";
    }

    try {
        UsuarioInstitucionalDTO usuario =
                consultaService.buscarIdentidadPorDniEnSede(
                        administrador.getSede().getId(),
                        dni);

        agregarDatosContexto(model, administrador);
        model.addAttribute("usuario", usuario);

        return "admin-sede/detalle-usuario";

    } catch (IllegalArgumentException e) {

        redirectAttributes.addFlashAttribute(
                "mensajeError", e.getMessage());

        return "redirect:/admin-sede/usuarios";
    }
}


    @GetMapping("/{identidadId}")
    @Transactional(readOnly = true)
    public String verUsuario(
            @PathVariable("identidadId") Long identidadId,
            Authentication authentication,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario administrador = obtenerPerfilSede(
                authentication, session);

        if (administrador == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            UsuarioInstitucionalDTO usuario =
                    consultaService.consultarUsuarioPorSede(
                            administrador.getSede().getId(),
                            identidadId);

            agregarDatosContexto(model, administrador);
            model.addAttribute("usuario", usuario);

            return "admin-sede/detalle-usuario";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError", e.getMessage());

            return "redirect:/admin-sede/usuarios";
        }
    }

    @PostMapping("/{identidadId}/perfiles")
    
    public String asignarPerfil(
            @PathVariable("identidadId") Long identidadId,
            @RequestParam("rol") String rolTexto,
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

        PerfilUsuario administrador = obtenerPerfilSede(
                authentication, session);

        if (administrador == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            

            RolUsuario rol = RolUsuario.valueOf(rolTexto);

            gestionService.asignarPerfilExistente(
                    identidadId,
                    rol,
                    administrador.getInstitucion().getId(),
                    administrador.getSede().getId(),
                    numeroLegajo,
                    curso,
                    division,
                    turno,
                    authentication.getName(),
                    administrador.getRol().name());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "Perfil asignado o reactivado correctamente.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError", e.getMessage());
        }

        return "redirect:/admin-sede/usuarios/" + identidadId;
    }

    @PostMapping("/{identidadId}/perfiles/{perfilId}/desactivar")
    
    public String desactivarPerfil(
            @PathVariable("identidadId") Long identidadId,
            @PathVariable("perfilId") Long perfilId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario administrador = obtenerPerfilSede(
                authentication, session);

        if (administrador == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            gestionService.desactivarPerfil(
                    identidadId,
                    perfilId,
                    administrador.getInstitucion().getId(),
                    administrador.getSede().getId(),
                    authentication.getName(),
                    administrador.getRol().name());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El perfil fue desactivado correctamente.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError", e.getMessage());
        }

        return "redirect:/admin-sede/usuarios/" + identidadId;
    }

    @PostMapping("/{identidadId}/perfiles/{perfilId}/reactivar")
    
    public String reactivarPerfil(
            @PathVariable("identidadId") Long identidadId,
            @PathVariable("perfilId") Long perfilId,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario administrador = obtenerPerfilSede(
                authentication, session);

        if (administrador == null) {
            return "redirect:/acceso-denegado";
        }

        try {
            gestionService.reactivarPerfil(
                    identidadId,
                    perfilId,
                    administrador.getInstitucion().getId(),
                    administrador.getSede().getId(),
                    authentication.getName(),
                    administrador.getRol().name());

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El perfil fue reactivado correctamente.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError", e.getMessage());
        }

        return "redirect:/admin-sede/usuarios/" + identidadId;
    }

    private PerfilUsuario obtenerPerfilSede(
            Authentication authentication,
            HttpSession session) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return null;
        }

        Object perfilIdObj = session.getAttribute("perfilUsuarioId");
        Object rolObj = session.getAttribute("rolSeleccionado");

        if (!(perfilIdObj instanceof Long perfilId)
                || !RolUsuario.ADMINISTRADOR_SEDE.name().equals(rolObj)) {
            return null;
        }

        PerfilUsuario perfil = perfilRepository
                .findByIdAndIdentidadUsuarioDniAndActivoTrue(
                        perfilId,
                        authentication.getName())
                .orElse(null);

        if (perfil == null
                || perfil.getRol() != RolUsuario.ADMINISTRADOR_SEDE) {
            return null;
        }

        perfil = perfilRepository.findWithAmbitosById(perfilId)
                .orElse(null);

        if (perfil == null
                || !perfil.isActivo()
                || perfil.getOrganizacion() == null
                || !perfil.getOrganizacion().isActiva()
                || perfil.getInstitucion() == null
                || !perfil.getInstitucion().isActiva()
                || perfil.getSede() == null
                || !perfil.getSede().isActiva()
                || perfil.getSede().getInstitucion() == null
                || !perfil.getSede().getInstitucion().getId()
                        .equals(perfil.getInstitucion().getId())) {
            return null;
        }

        return perfil;
    }

    private void agregarDatosContexto(
            Model model, PerfilUsuario administrador) {

        model.addAttribute(
                "nombreInstitucion",
                administrador.getInstitucion().getNombre());

        model.addAttribute(
                "nombreSede",
                administrador.getSede().getNombre());

        model.addAttribute(
                "nombreOrganizacion",
                administrador.getOrganizacion().getNombre());
    }
}
