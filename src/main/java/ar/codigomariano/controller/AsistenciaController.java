
package ar.codigomariano.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.codigomariano.ejemplo1.domain.EstadoAsistencia;
import ar.codigomariano.ejemplo1.domain.IntegracionGrupoAcademico;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.service.AsistenciaService;

import jakarta.servlet.http.HttpSession;
import java.util.Map;
import ar.codigomariano.ejemplo1.domain.Asistencia;
import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.PeriodoLectivo;
import ar.codigomariano.repository.GrupoAcademicoRepository;
import ar.codigomariano.repository.PeriodoLectivoRepository;

@Controller
@RequestMapping("/preceptor/asistencia")
public class AsistenciaController {

    private final PerfilUsuarioRepository perfilUsuarioRepository;
    private final AsistenciaService asistenciaService;
    private final GrupoAcademicoRepository grupoAcademicoRepository;
    private final PeriodoLectivoRepository periodoLectivoRepository;

    public AsistenciaController(
            PerfilUsuarioRepository perfilUsuarioRepository,
            AsistenciaService asistenciaService,
            GrupoAcademicoRepository grupoAcademicoRepository,
            PeriodoLectivoRepository periodoLectivoRepository) {

        this.perfilUsuarioRepository = perfilUsuarioRepository;
        this.asistenciaService = asistenciaService;
        this.grupoAcademicoRepository = grupoAcademicoRepository;
        this.periodoLectivoRepository = periodoLectivoRepository;
    }
    
    @GetMapping
    public String mostrarNomina(
    		@RequestParam("grupoId") Long grupoId,
            @RequestParam("periodoId") Long periodoId,
            @RequestParam("fecha")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilPreceptor(
                authentication, session
        );

        Long institucionId = perfil.getInstitucion().getId();

        var nomina = asistenciaService.obtenerNominaDiaria(
                grupoId,
                periodoId,
                fecha,
                perfil.getId(),
                institucionId
        );
        
        Map<Long, Asistencia> asistencias =
                asistenciaService.obtenerAsistenciasDiarias(
                        grupoId,
                        periodoId,
                        fecha,
                        perfil.getId(),
                        institucionId
                );
        
        GrupoAcademico grupo = grupoAcademicoRepository
                .findById(grupoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el grupo académico."
                ));

        PeriodoLectivo periodo = periodoLectivoRepository
                .findById(periodoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el período lectivo."
                ));

        if (grupo.getOfertaEducativa() == null
                || periodo.getOfertaEducativa() == null
                || !grupo.getOfertaEducativa().getId()
                        .equals(periodo.getOfertaEducativa().getId())
                || grupo.getOfertaEducativa().getInstitucion() == null
                || !grupo.getOfertaEducativa().getInstitucion().getId()
                        .equals(institucionId)) {

            throw new IllegalArgumentException(
                    "El grupo y el período no pertenecen a tu institución."
            );
        }

        model.addAttribute("grupo", grupo);
        model.addAttribute("periodo", periodo);

        model.addAttribute("asistencias", asistencias);
        model.addAttribute("perfil", perfil);
        model.addAttribute("nomina", nomina);
        model.addAttribute("grupoId", grupoId);
        model.addAttribute("periodoId", periodoId);
        model.addAttribute("fecha", fecha);
        model.addAttribute("estadosDisponibles", EstadoAsistencia.values());

        return "preceptor/asistencia";
    }
    
    @GetMapping("/consulta")
    public String consultarAsistencias(
            @RequestParam("grupoId") Long grupoId,
            @RequestParam("periodoId") Long periodoId,
            @RequestParam(value = "fecha", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,
            Authentication authentication,
            HttpSession session,
            Model model) {

        PerfilUsuario perfil = obtenerPerfilPreceptor(
                authentication, session
        );

        Long institucionId = perfil.getInstitucion().getId();

        GrupoAcademico grupo = grupoAcademicoRepository
                .findById(grupoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el grupo académico."
                ));

        PeriodoLectivo periodo = periodoLectivoRepository
                .findById(periodoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el período lectivo."
                ));

        if (grupo.getOfertaEducativa() == null
                || periodo.getOfertaEducativa() == null
                || !grupo.getOfertaEducativa().getId()
                        .equals(periodo.getOfertaEducativa().getId())
                || grupo.getOfertaEducativa().getInstitucion() == null
                || !grupo.getOfertaEducativa().getInstitucion().getId()
                        .equals(institucionId)) {

            throw new IllegalArgumentException(
                    "El grupo y el período no pertenecen a tu institución."
            );
        }

        model.addAttribute("perfil", perfil);
        model.addAttribute("grupo", grupo);
        model.addAttribute("periodo", periodo);
        model.addAttribute("grupoId", grupoId);
        model.addAttribute("periodoId", periodoId);
        model.addAttribute("fecha", fecha);

        if (fecha != null) {

            Map<Long, Asistencia> asistencias =
                    asistenciaService.obtenerAsistenciasDiarias(
                            grupoId,
                            periodoId,
                            fecha,
                            perfil.getId(),
                            institucionId
                    );

            model.addAttribute("asistencias", asistencias);
        }

        return "preceptor/consulta-asistencias";
    }

    @PostMapping("/registrar")
    public String registrarAsistenciaGrupal(
    		@RequestParam("grupoId") Long grupoId,
            @RequestParam("periodoId") Long periodoId,
            @RequestParam("fecha")          
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fecha,
            @RequestParam Map<String, String> parametros,
            Authentication authentication,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {

            PerfilUsuario perfil = obtenerPerfilPreceptor(
                    authentication, session
            );

            Map<Long, EstadoAsistencia> estados = new HashMap<>();
            Map<Long, String> observaciones = new HashMap<>();

            for (Map.Entry<String, String> entrada : parametros.entrySet()) {

                String clave = entrada.getKey();
                String valor = entrada.getValue();

                if (clave.startsWith("estados[")
                        && clave.endsWith("]")) {

                    Long integracionId = obtenerIdDeCampo(clave);

                    EstadoAsistencia estado =
                            EstadoAsistencia.valueOf(valor);

                    estados.put(integracionId, estado);
                }

                if (clave.startsWith("observaciones[")
                        && clave.endsWith("]")) {

                    Long integracionId = obtenerIdDeCampo(clave);

                    observaciones.put(integracionId, valor);
                }
            }

            asistenciaService.registrarAsistenciaGrupal(
                    grupoId,
                    periodoId,
                    fecha,
                    estados,
                    observaciones,
                    perfil.getId(),
                    perfil.getInstitucion().getId()
            );

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "La asistencia del grupo se registró correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    e.getMessage()
            );
        }

        redirectAttributes.addAttribute("grupoId", grupoId);
        redirectAttributes.addAttribute("periodoId", periodoId);
        redirectAttributes.addAttribute("fecha", fecha.toString());

        return "redirect:/preceptor/asistencia";
    }

    private PerfilUsuario obtenerPerfilPreceptor(
            Authentication authentication,
            HttpSession session) {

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

        String rol =
                (String) session.getAttribute("rolSeleccionado");

        if (perfilUsuarioId == null
                || institucionId == null
                || !RolUsuario.PRECEPTOR.name().equals(rol)) {

            throw new IllegalArgumentException(
                    "No tenés un perfil de preceptor seleccionado."
            );
        }

        PerfilUsuario perfil = perfilUsuarioRepository
                .findWithAmbitosById(perfilUsuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el perfil seleccionado."
                ));

        if (!perfil.isActivo()
                || perfil.getRol() != RolUsuario.PRECEPTOR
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

    private Long obtenerIdDeCampo(String clave) {

        int inicio = clave.indexOf('[');
        int fin = clave.indexOf(']');

        if (inicio < 0 || fin <= inicio + 1) {
            throw new IllegalArgumentException(
                    "El formulario contiene un identificador inválido."
            );
        }

        return Long.valueOf(
                clave.substring(inicio + 1, fin)
        );
    }
}
