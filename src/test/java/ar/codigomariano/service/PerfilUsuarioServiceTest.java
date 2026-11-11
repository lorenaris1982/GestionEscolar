
package ar.codigomariano.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.Pais;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.IdentidadUsuarioRepository;

@ExtendWith(MockitoExtension.class)
class PerfilUsuarioServiceTest {

    @Mock
    private IdentidadUsuarioRepository identidadRepository;

    @InjectMocks
    private PerfilUsuarioService perfilUsuarioService;

    private Institucion crearInstitucion(String nombre) {
        Pais pais = new Pais("Argentina", "ARG");
        Organizacion organizacion =
                new Organizacion("Organización " + nombre, "PRIVADA", pais);

        return new Institucion(nombre, organizacion);
    }

    @Test
    void asignarPerfilCuandoIdentidadExiste() {

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucion = crearInstitucion("Instituto A");

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        when(identidadRepository.save(identidad))
                .thenReturn(identidad);

        PerfilUsuario resultado =
                perfilUsuarioService.asignarPerfil(
                        1L,
                        RolUsuario.ALUMNO,
                        null,
                        institucion,
                        null
                );

        assertNotNull(resultado);
        assertEquals(RolUsuario.ALUMNO, resultado.getRol());
        assertEquals(identidad, resultado.getIdentidadUsuario());
        assertEquals(institucion, resultado.getInstitucion());

        verify(identidadRepository).save(identidad);
    }

    @Test
    void noAsignarPerfilCuandoIdentidadNoExiste() {

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> perfilUsuarioService.asignarPerfil(
                        1L,
                        RolUsuario.ALUMNO,
                        null,
                        crearInstitucion("Instituto A"),
                        null
                )
        );

        verify(identidadRepository, never()).save(
                org.mockito.ArgumentMatchers.any(IdentidadUsuario.class)
        );
    }

    @Test
    void rechazarAsignacionDePerfilDuplicado() {

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucion = crearInstitucion("Instituto A");

        identidad.agregarPerfil(
                new PerfilUsuario(
                        RolUsuario.ALUMNO,
                        null,
                        institucion,
                        null
                )
        );

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        assertThrows(
                IllegalArgumentException.class,
                () -> perfilUsuarioService.asignarPerfil(
                        1L,
                        RolUsuario.ALUMNO,
                        null,
                        institucion,
                        null
                )
        );

        verify(identidadRepository, never()).save(
                org.mockito.ArgumentMatchers.any(IdentidadUsuario.class)
        );
    }

    @Test
    void permitirMismoRolEnInstitucionesDiferentes() {

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucionA = crearInstitucion("Instituto A");
        Institucion institucionB = crearInstitucion("Instituto B");

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        when(identidadRepository.save(identidad))
                .thenReturn(identidad);

        perfilUsuarioService.asignarPerfil(
                1L, RolUsuario.PROFESOR,
                null, institucionA, null
        );

        perfilUsuarioService.asignarPerfil(
                1L, RolUsuario.PROFESOR,
                null, institucionB, null
        );

        assertEquals(2, identidad.getPerfiles().size());
        verify(identidadRepository, org.mockito.Mockito.times(2))
                .save(identidad);
    }

    @Test
    void quitarPerfilCuandoExiste() {

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucion = crearInstitucion("Instituto A");

        identidad.agregarPerfil(
                new PerfilUsuario(
                        RolUsuario.ALUMNO,
                        null,
                        institucion,
                        null
                )
        );

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        when(identidadRepository.save(identidad))
                .thenReturn(identidad);

        perfilUsuarioService.quitarPerfil(
                1L,
                RolUsuario.ALUMNO,
                null,
                institucion,
                null
        );

        assertEquals(0, identidad.getPerfiles().size());

        verify(identidadRepository).save(identidad);
    }

    @Test
    void noQuitarPerfilCuandoNoEstaAsignado() {

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucion = crearInstitucion("Instituto A");

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        assertThrows(
                IllegalArgumentException.class,
                () -> perfilUsuarioService.quitarPerfil(
                        1L,
                        RolUsuario.ALUMNO,
                        null,
                        institucion,
                        null
                )
        );

        verify(identidadRepository, never()).save(identidad);
    }

    @Test
    void consultarPerfilesCuandoIdentidadExiste() {

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        identidad.agregarPerfil(
                new PerfilUsuario(RolUsuario.ALUMNO)
        );

        identidad.agregarPerfil(
                new PerfilUsuario(RolUsuario.PROFESOR)
        );

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        java.util.List<PerfilUsuario> resultado =
                perfilUsuarioService.consultarPerfiles(1L);

        assertEquals(2, resultado.size());
        assertEquals(RolUsuario.ALUMNO, resultado.get(0).getRol());
        assertEquals(RolUsuario.PROFESOR, resultado.get(1).getRol());
    }

    @Test
    void consultarPerfilesCuandoIdentidadNoExiste() {

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> perfilUsuarioService.consultarPerfiles(1L)
        );
    }
}
