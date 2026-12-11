
package ar.codigomariano.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.exception.AlumnoInvalidoException;
import ar.codigomariano.repository.AlumnoRepository;

@ExtendWith(MockitoExtension.class)
class AlumnoServiceTest {

    @Mock
    private AlumnoRepository alumnoRepository;

    @Mock
    private PerfilUsuario perfilUsuario;

    @Mock
    private IdentidadUsuario identidadUsuario;

    @Mock
    private Institucion institucion;

    @InjectMocks
    private AlumnoService alumnoService;


private Alumno crearAlumno(String dni) {

    org.mockito.Mockito.lenient()
            .when(perfilUsuario.getRol())
            .thenReturn(RolUsuario.ALUMNO);

    org.mockito.Mockito.lenient()
            .when(perfilUsuario.getInstitucion())
            .thenReturn(institucion);

    org.mockito.Mockito.lenient()
            .when(perfilUsuario.getIdentidadUsuario())
            .thenReturn(identidadUsuario);

    org.mockito.Mockito.lenient()
            .when(identidadUsuario.getDni())
            .thenReturn(dni);

    org.mockito.Mockito.lenient()
            .when(identidadUsuario.getNombre())
            .thenReturn("Ana");

    org.mockito.Mockito.lenient()
            .when(identidadUsuario.getApellido())
            .thenReturn("Perez");

    org.mockito.Mockito.lenient()
            .when(identidadUsuario.getMail())
            .thenReturn("ana@email.com");

    org.mockito.Mockito.lenient()
            .when(identidadUsuario.getFechaNacimiento())
            .thenReturn("15/05/2010");

    org.mockito.Mockito.lenient()
            .when(identidadUsuario.getTelefono())
            .thenReturn("1122334455");

    return new Alumno(
            perfilUsuario,
            dni,
            "5",
            "A",
            "Mañana"
    );
}


    @Test
    void debeRechazarDniConMenosDeOchoNumeros() {

        Alumno alumno = crearAlumno("1234567");

        assertThrows(
                AlumnoInvalidoException.class,
                () -> alumnoService.guardar(alumno)
        );
    }

    @Test
    void debeRechazarAlumnoSinDni() {

        Alumno alumno = crearAlumno("");

        assertThrows(
                AlumnoInvalidoException.class,
                () -> alumnoService.guardar(alumno)
        );
    }

    @Test
    void debeRechazarAlumnoSinNombre() {

        Alumno alumno = crearAlumno("12345678");

        when(identidadUsuario.getNombre()).thenReturn("");

        assertThrows(
                AlumnoInvalidoException.class,
                () -> alumnoService.guardar(alumno)
        );
    }

    @Test
    void debeRechazarMailInvalido() {

        Alumno alumno = crearAlumno("12345678");

        when(identidadUsuario.getMail()).thenReturn("correo-invalido");

        assertThrows(
                AlumnoInvalidoException.class,
                () -> alumnoService.guardar(alumno)
        );
    }

    @Test
    void debeRechazarFechaDeNacimientoInvalida() {

        Alumno alumno = crearAlumno("12345678");

        when(identidadUsuario.getFechaNacimiento())
                .thenReturn("31/02/2010");

        assertThrows(
                AlumnoInvalidoException.class,
                () -> alumnoService.guardar(alumno)
        );
    }

    @Test
    void debeGuardarAlumnoValido() {

        Alumno alumno = crearAlumno("12345678");

        when(alumnoRepository.save(alumno)).thenReturn(alumno);

        Alumno resultado = alumnoService.guardar(alumno);

        assertNotNull(resultado);
        assertEquals("12345678", resultado.getIdentidadUsuario().getDni());
        assertEquals("Ana", resultado.getIdentidadUsuario().getNombre());

        verify(alumnoRepository).save(alumno);
    }
}
