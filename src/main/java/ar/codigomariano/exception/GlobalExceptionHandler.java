package ar.codigomariano.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice

public class GlobalExceptionHandler {
      
	@ExceptionHandler(AlumnoNoEncontradoException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String alumnoNoEncontrado(AlumnoNoEncontradoException ex) {
		
		return ex.getMessage();
		
	}
}
