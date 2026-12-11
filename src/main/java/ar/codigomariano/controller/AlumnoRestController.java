
package ar.codigomariano.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import ar.codigomariano.dto.AlumnoDTO;
import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.service.AlumnoService;

@RestController
public class AlumnoRestController {

    private final AlumnoService alumnoService;

    public AlumnoRestController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }

    @GetMapping("/api/alumnos")
    public List<AlumnoDTO> listarAlumnos() {

        return alumnoService.listarTodos()
                .stream()
                .map(this::convertirADTO)
                .toList();
    }

    @GetMapping("/api/alumnos/{id}")
    public AlumnoDTO buscarAlumnoPorId(@PathVariable("id") Long id) {

        Alumno alumno = alumnoService.buscarPorId(id);

        return convertirADTO(alumno);
    }

    private AlumnoDTO convertirADTO(Alumno alumno) {

        IdentidadUsuario identidad = alumno.getIdentidadUsuario();

        return new AlumnoDTO(
                alumno.getId(),
                identidad.getNombre(),
                identidad.getApellido(),
                identidad.getDni(),
                identidad.getFechaNacimiento(),
                identidad.getMail(),
                identidad.getTelefono(),
                alumno.getNumeroLegajo(),
                alumno.getCurso(),
                alumno.getDivision(),
                alumno.getTurno()
        );
    }
}

