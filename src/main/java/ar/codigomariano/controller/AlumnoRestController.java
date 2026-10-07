package ar.codigomariano.controller;

import java.util.List;
import java.util.stream.Collectors;


import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


import ar.codigomariano.service.AlumnoService;
import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.dto.AlumnoDTO;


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
	    		
	    		.map(alumno -> new AlumnoDTO(
	    				alumno.getId(),
	    				alumno.getNombre(),
	    				alumno.getApellido(),
	    				alumno.getDni(),
	    				alumno.getFechaNacimiento(),
	    				alumno.getMail(),
	    				alumno.getTelefono(),
	    				alumno.getNumeroLegajo(),
	    				alumno.getCurso(),
	    				alumno.getDivision(),
	    				alumno.getTurno()
	    			 				
	    			))
	    		.collect(Collectors.toList());
	    
	}
	

	@GetMapping("/api/alumnos/{id}")
	public AlumnoDTO buscarAlumnoPorId(@PathVariable ("id")Long id) {
		Alumno alumno = alumnoService.buscarPorId(id);
		
		return new AlumnoDTO(
				alumno.getId(),
				alumno.getNombre(),
				alumno.getApellido(),
				alumno.getDni(),
				alumno.getFechaNacimiento(),
				alumno.getMail(),
				alumno.getTelefono(),
				alumno.getNumeroLegajo(),
				alumno.getCurso(),
				alumno.getDivision(),
				alumno.getTurno()
				);
				
		
	}

}
