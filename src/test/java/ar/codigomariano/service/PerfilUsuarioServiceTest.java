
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
import ar.codigomariano.ejemplo1.domain.TipoGestionInstitucion;
import ar.codigomariano.repository.IdentidadUsuarioRepository;
import ar.codigomariano.repository.PerfilUsuarioRepository;

@ExtendWith(MockitoExtension.class)
class PerfilUsuarioServiceTest {

    @Mock
    private IdentidadUsuarioRepository identidadRepository;

    @Mock
    private PerfilUsuarioRepository perfilUsuarioRepository;

    @InjectMocks
    private PerfilUsuarioService perfilUsuarioService;

    private void configurarGuardadoPerfil() {
        org.mockito.Mockito.when(
                perfilUsuarioRepository.save(
                        org.mockito.ArgumentMatchers.any(PerfilUsuario.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    private Institucion crearInstitucion(String nombre) {
        Pais pais = new Pais("Argentina", "ARG");

        Organizacion organizacion =
                new Organizacion("Organización de prueba", pais);

        return new Institucion(
                nombre,
                organizacion,
                TipoGestionInstitucion.PRIVADA
        );
    }

    @Test
    void asignarPerfilCuandoIdentidadExiste() {

        configurarGuardadoPerfil();

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucion = crearInstitucion("Instituto A");

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        PerfilUsuario resultado =
                perfilUsuarioService.asignarPerfil(
                        1L,
                        RolUsuario.ALUMNO,
                        institucion.getOrganizacion(),
                        institucion,
                        null
                );

        assertNotNull(resultado);
        assertEquals(RolUsuario.ALUMNO, resultado.getRol());
        assertEquals(identidad, resultado.getIdentidadUsuario());
        assertEquals(institucion, resultado.getInstitucion());

        verify(perfilUsuarioRepository).save(resultado);
    }

    @Test
    void noAsignarPerfilCuandoIdentidadNoExiste() {

        Institucion institucion = crearInstitucion("Instituto A");

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> perfilUsuarioService.asignarPerfil(
                        1L,
                        RolUsuario.ALUMNO,
                        institucion.getOrganizacion(),
                        institucion,
                        null
                )
        );

        verify(perfilUsuarioRepository, never()).save(
                org.mockito.ArgumentMatchers.any(PerfilUsuario.class)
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
                        institucion.getOrganizacion(),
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
                        institucion.getOrganizacion(),
                        institucion,
                        null
                )
        );

        verify(perfilUsuarioRepository, never()).save(
                org.mockito.ArgumentMatchers.any(PerfilUsuario.class)
        );
    }

    @Test
    void permitirMismoRolEnInstitucionesDiferentes() {

        configurarGuardadoPerfil();

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucionA = crearInstitucion("Instituto A");
        Institucion institucionB = crearInstitucion("Instituto B");

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        perfilUsuarioService.asignarPerfil(
                1L,
                RolUsuario.PROFESOR,
                institucionA.getOrganizacion(),
                institucionA,
                null
        );

        perfilUsuarioService.asignarPerfil(
                1L,
                RolUsuario.PROFESOR,
                institucionB.getOrganizacion(),
                institucionB,
                null
        );

        assertEquals(2, identidad.getPerfiles().size());

        verify(perfilUsuarioRepository,
                org.mockito.Mockito.times(2))
                .save(org.mockito.ArgumentMatchers.any(PerfilUsuario.class));
    }

    @Test
    void quitarPerfilCuandoExiste() {

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucion = crearInstitucion("Instituto A");

        PerfilUsuario perfil = new PerfilUsuario(
                RolUsuario.ALUMNO,
                institucion.getOrganizacion(),
                institucion,
                null
        );

        identidad.agregarPerfil(perfil);

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        when(identidadRepository.save(identidad))
                .thenReturn(identidad);

        perfilUsuarioService.quitarPerfil(
                1L,
                RolUsuario.ALUMNO,
                institucion.getOrganizacion(),
                institucion,
                null
        );

        assertEquals(1, identidad.getPerfiles().size());
        assertEquals(false, perfil.isActivo());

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
                        institucion.getOrganizacion(),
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

