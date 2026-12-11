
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.Profesor;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.repository.ProfesorRepository;
import ar.codigomariano.service.ProfesorService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin-institucional/profesores")
public class ProfesorInstitucionalController {

    private final PerfilUsuarioRepository perfilRepository;
    private final ProfesorRepository profesorRepository;
    private final ProfesorService profesorService;

    public ProfesorInstitucionalController(
            PerfilUsuarioRepository perfilRepository,
            ProfesorRepository profesorRepository,
            ProfesorService profesorService) {

        this.perfilRepository = perfilRepository;
        this.profesorRepository = profesorRepository;
        this.profesorService = profesorService;
    }

    // =====================================================
    // LISTAR PROFESORES
    // =====================================================

    @GetMapping
    @Transactional(readOnly = true)
    public String listar(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario administrador =
                obtenerPerfilInstitucional(authentication, session);

        if (administrador == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId =
                administrador.getInstitucion().getId();

        List<Profesor> profesores =
                profesorService.listarPorInstitucion(institucionId);

        model.addAttribute(
                "nombreInstitucion",
                administrador.getInstitucion().getNombre());

        model.addAttribute("profesores", profesores);

        return "admin-institucional/profesores";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE ALTA
    // =====================================================

    @GetMapping("/registrar")
    @Transactional(readOnly = true)
    public String mostrarFormulario(
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario administrador =
                obtenerPerfilInstitucional(authentication, session);

        if (administrador == null) {
            return "redirect:/acceso-denegado";
        }

        Long institucionId =
                administrador.getInstitucion().getId();

        List<PerfilUsuario> perfilesDocentes =
                perfilRepository.findByRolAndInstitucionIdAndActivoTrue(
                        RolUsuario.PROFESOR,
                        institucionId);

        // Excluir perfiles que ya tienen una ficha docente.
        List<PerfilUsuario> disponibles = perfilesDocentes.stream()
                .filter(perfil ->
                        !profesorRepository
                                .findByPerfilUsuarioId(perfil.getId())
                                .isPresent())
                .toList();

        model.addAttribute(
                "nombreInstitucion",
                administrador.getInstitucion().getNombre());

        model.addAttribute("perfilesDocentes", disponibles);

        return "admin-institucional/registrar-profesor";
    }

    // =====================================================
    // REGISTRAR FICHA DOCENTE
    // =====================================================

    @PostMapping("/registrar")
    public String registrar(
            @RequestParam("perfilUsuarioId") Long perfilUsuarioId,
            @RequestParam("especialidad") String especialidad,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        PerfilUsuario administrador =
                obtenerPerfilInstitucional(authentication, session);

        if (administrador == null) {
            return "redirect:/acceso-denegado";
        }

        try {

            if (perfilUsuarioId == null) {
                throw new IllegalArgumentException(
                        "Debe seleccionar un perfil docente.");
            }

            Long institucionId =
                    administrador.getInstitucion().getId();

            PerfilUsuario perfilDocente =
                    perfilRepository.findWithAmbitosById(perfilUsuarioId)
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "No se encontró el perfil docente."));

            // Validación de pertenencia y estado.
            if (!perfilDocente.isActivo()
                    || perfilDocente.getRol() != RolUsuario.PROFESOR
                    || perfilDocente.getInstitucion() == null
                    || !institucionId.equals(
                            perfilDocente.getInstitucion().getId())
                    || perfilDocente.getIdentidadUsuario() == null) {

                throw new IllegalArgumentException(
                        "El perfil seleccionado no es un profesor activo de esta institución.");
            }

            // Evitar fichas docentes duplicadas.
            if (profesorRepository
                    .findByPerfilUsuarioId(perfilUsuarioId)
                    .isPresent()) {

                throw new IllegalArgumentException(
                        "Este perfil ya tiene una ficha docente.");
            }

            Profesor profesor =
                    new Profesor(perfilDocente, especialidad);

            profesorService.guardar(profesor);

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La ficha docente se registró correctamente.");

            return "redirect:/admin-institucional/profesores";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage());

            return "redirect:/admin-institucional/profesores/registrar";
        }
    }

    // =====================================================
    // VALIDAR ADMINISTRADOR INSTITUCIONAL ACTIVO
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

        PerfilUsuario perfil =
                perfilRepository.findWithAmbitosById(perfilId)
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
                || !institucionId.equals(
                        perfil.getInstitucion().getId())) {

            return null;
        }

        return perfil;
    }
}
