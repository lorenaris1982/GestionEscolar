
package ar.codigomariano.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.repository.PerfilUsuarioRepository;
import ar.codigomariano.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PerfilUsuarioRepository perfilUsuarioRepository;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            PerfilUsuarioRepository perfilUsuarioRepository) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.perfilUsuarioRepository = perfilUsuarioRepository;
    }

    @PostMapping("/perfiles")
    public ResponseEntity<?> listarPerfiles(
            @RequestBody Map<String, String> datos) {

        try {
            Authentication autenticacion =
                    autenticar(datos);

            UserDetails usuario =
                    (UserDetails) autenticacion.getPrincipal();

            List<Map<String, Object>> perfiles =
                    perfilUsuarioRepository
                            .findByIdentidadUsuarioDniAndActivoTrue(
                                    usuario.getUsername()
                            )
                            .stream()
                            .map(this::convertirPerfil)
                            .toList();

            return ResponseEntity.ok(
                    Map.of("perfiles", perfiles)
            );

        } catch (org.springframework.security.core.AuthenticationException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error",
                            "DNI o contraseña incorrectos."
                    ));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, Object> datos) {

        try {
            Authentication autenticacion =
                    autenticar(datos);

            UserDetails usuario =
                    (UserDetails) autenticacion.getPrincipal();

            Object perfilIdDato = datos.get("perfilId");

            if (!(perfilIdDato instanceof Number)) {
                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "error",
                                "Debe seleccionar un perfil válido."
                        ));
            }

            Long perfilId =
                    ((Number) perfilIdDato).longValue();

            PerfilUsuario perfil =
                    perfilUsuarioRepository
                            .findByIdAndIdentidadUsuarioDniAndActivoTrue(
                                    perfilId,
                                    usuario.getUsername()
                            )
                            .orElse(null);

            if (perfil == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "error",
                                "El perfil no existe, no pertenece al usuario o está inactivo."
                        ));
            }

            String token = jwtService.generarToken(
                    usuario,
                    perfil.getId()
            );

            return ResponseEntity.ok(
                    Map.of("token", token)
            );

        } catch (org.springframework.security.core.AuthenticationException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "error",
                            "DNI o contraseña incorrectos."
                    ));
        }
    }

    private Authentication autenticar(Map<String, ?> datos) {

        Object dni = datos.get("dni");
        Object contrasena = datos.get("contrasena");

        if (!(dni instanceof String)
                || !(contrasena instanceof String)
                || ((String) dni).isBlank()
                || ((String) contrasena).isBlank()) {

            throw new IllegalArgumentException(
                    "El DNI y la contraseña son obligatorios."
            );
        }

        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dni,
                        contrasena
                )
        );
    }

    private Map<String, Object> convertirPerfil(
            PerfilUsuario perfil) {

        Map<String, Object> resultado = new HashMap<>();

        resultado.put("perfilId", perfil.getId());
        resultado.put("rol", perfil.getRol().name());

        resultado.put(
                "organizacionId",
                perfil.getOrganizacion() != null
                        ? perfil.getOrganizacion().getId()
                        : null
        );

        resultado.put(
                "institucionId",
                perfil.getInstitucion() != null
                        ? perfil.getInstitucion().getId()
                        : null
        );

        resultado.put(
                "sedeId",
                perfil.getSede() != null
                        ? perfil.getSede().getId()
                        : null
        );

        return resultado;
    }
}

