
package ar.codigomariano.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ar.codigomariano.ejemplo1.domain.AsignacionCargo;
import ar.codigomariano.ejemplo1.domain.CargoInstitucional;
import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.Pais;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.repository.AsignacionCargoRepository;
import ar.codigomariano.repository.IdentidadUsuarioRepository;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.SedeRepository;
import ar.codigomariano.ejemplo1.domain.TipoGestionInstitucion;

@ExtendWith(MockitoExtension.class)
class AsignacionCargoServiceTest {

    @Mock
    private AsignacionCargoRepository cargoRepository;

    @Mock
    private IdentidadUsuarioRepository identidadRepository;

    @Mock
    private InstitucionRepository institucionRepository;

    @Mock
    private SedeRepository sedeRepository;

    @InjectMocks
    private AsignacionCargoService asignacionCargoService;

    private Institucion crearInstitucion() {
        Pais pais = new Pais("Argentina", "ARG");

        Organizacion organizacion =
                new Organizacion("Organización de prueba", pais);

        return new Institucion(
                "Instituto de prueba",
                organizacion,
                TipoGestionInstitucion.PRIVADA
        );
    }

    @Test
    void asignarCargoCuandoLosDatosSonValidos() {

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucion = crearInstitucion();

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        when(institucionRepository.findById(1L))
                .thenReturn(Optional.of(institucion));

        when(cargoRepository.findByIdentidadUsuarioId(1L))
                .thenReturn(List.of());

        when(cargoRepository.save(
                org.mockito.ArgumentMatchers.any(AsignacionCargo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AsignacionCargo resultado =
                asignacionCargoService.asignarCargo(
                        1L,
                        CargoInstitucional.DIRECTOR,
                        1L,
                        null
                );

        assertNotNull(resultado);
        assertEquals(CargoInstitucional.DIRECTOR, resultado.getCargo());
        assertEquals(identidad, resultado.getIdentidadUsuario());
        assertEquals(institucion, resultado.getInstitucion());
        assertEquals(true, resultado.isActivo());

        verify(cargoRepository).save(
                org.mockito.ArgumentMatchers.any(AsignacionCargo.class));
    }

    @Test
    void rechazarCargoDuplicadoEnElMismoAmbito() {

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucion = crearInstitucion();

        AsignacionCargo existente = new AsignacionCargo(
                CargoInstitucional.DIRECTOR,
                identidad,
                institucion,
                null
        );

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.of(identidad));

        when(institucionRepository.findById(1L))
                .thenReturn(Optional.of(institucion));

        when(cargoRepository.findByIdentidadUsuarioId(1L))
                .thenReturn(List.of(existente));

        assertThrows(
                IllegalArgumentException.class,
                () -> asignacionCargoService.asignarCargo(
                        1L,
                        CargoInstitucional.DIRECTOR,
                        1L,
                        null
                )
        );

        verify(cargoRepository, never()).save(
                org.mockito.ArgumentMatchers.any(AsignacionCargo.class));
    }

    @Test
    void noAsignarCargoCuandoLaIdentidadNoExiste() {

        when(identidadRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> asignacionCargoService.asignarCargo(
                        1L,
                        CargoInstitucional.DIRECTOR,
                        1L,
                        null
                )
        );

        verify(cargoRepository, never()).save(
                org.mockito.ArgumentMatchers.any(AsignacionCargo.class));
    }

    @Test
    void darDeBajaCargoSinEliminarlo() {

        IdentidadUsuario identidad =
                new IdentidadUsuario("30123456", "Clave123");

        Institucion institucion = crearInstitucion();

        AsignacionCargo asignacion = new AsignacionCargo(
                CargoInstitucional.DIRECTOR,
                identidad,
                institucion,
                null
        );

        when(cargoRepository.findById(1L))
                .thenReturn(Optional.of(asignacion));

        when(cargoRepository.save(asignacion))
                .thenReturn(asignacion);

        asignacionCargoService.darDeBajaCargo(1L);

        assertFalse(asignacion.isActivo());

        verify(cargoRepository).save(asignacion);
    }

    @Test
    void consultarCargosPorIdentidad() {

        when(identidadRepository.existsById(1L))
                .thenReturn(true);

        AsignacionCargo asignacion = new AsignacionCargo(
                CargoInstitucional.DIRECTOR,
                new IdentidadUsuario("30123456", "Clave123"),
                crearInstitucion(),
                null
        );

        when(cargoRepository.findByIdentidadUsuarioId(1L))
                .thenReturn(List.of(asignacion));

        List<AsignacionCargo> resultado =
                asignacionCargoService.consultarCargosPorIdentidad(1L);

        assertEquals(1, resultado.size());
        assertEquals(
                CargoInstitucional.DIRECTOR,
                resultado.get(0).getCargo()
        );
    }
}
