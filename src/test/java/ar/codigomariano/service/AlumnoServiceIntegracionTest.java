
package ar.codigomariano.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.Pais;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.ejemplo1.domain.TipoGestionInstitucion;
import ar.codigomariano.repository.AlumnoRepository;
import ar.codigomariano.repository.IdentidadUsuarioRepository;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.OrganizacionRepository;
import ar.codigomariano.repository.PaisRepository;

@SpringBootTest
@Transactional
class AlumnoServiceIntegracionTest {

    @Autowired
    private AlumnoService alumnoService;

    @Autowired
    private AlumnoRepository alumnoRepository;

    @Autowired
    private IdentidadUsuarioRepository identidadUsuarioRepository;

    @Autowired
    private PaisRepository paisRepository;

    @Autowired
    private OrganizacionRepository organizacionRepository;

    @Autowired
    private InstitucionRepository institucionRepository;

    @Test
    void debeGuardarYRecuperarAlumnoDesdeLaBaseDeDatos() {

        Pais pais = paisRepository.findByCodigoIso("ARG")
                .orElseGet(() -> paisRepository.save(
                        new Pais("Argentina", "ARG")));

        Organizacion organizacion = organizacionRepository.findByPais(pais)
                .orElseGet(() -> organizacionRepository.save(
                        new Organizacion(
                                "Organización Educativa de Argentina",
                                pais)));

        Institucion institucion = institucionRepository.save(
                new Institucion(
                        "Escuela de prueba",
                        organizacion,
                        TipoGestionInstitucion.PUBLICA));

        // Genera un DNI diferente en cada ejecución de la prueba.
        
        String dni = String.valueOf(
                10000000L + (System.nanoTime() % 90000000L)
        );
        
        IdentidadUsuario identidad = new IdentidadUsuario(
                "Laura", "Gomez", dni, "Clave123");

        identidad.completarDatos(
                "20/08/2010",
                "laura@email.com",
                "1122334455");

        PerfilUsuario perfil = new PerfilUsuario(
                RolUsuario.ALUMNO,
                organizacion,
                institucion,
                null);

        identidad.agregarPerfil(perfil);
        identidadUsuarioRepository.save(identidad);

        Alumno alumno = new Alumno(
                perfil,
                dni,
                "5",
                "A",
                "Mañana");

        Alumno guardado = alumnoService.guardar(alumno);

        assertNotNull(guardado.getId());

        Alumno encontrado = alumnoRepository.findById(guardado.getId())
                .orElseThrow();

        assertEquals(
                "Laura",
                encontrado.getIdentidadUsuario().getNombre());

        assertEquals(
                dni,
                encontrado.getIdentidadUsuario().getDni());
    }
}
