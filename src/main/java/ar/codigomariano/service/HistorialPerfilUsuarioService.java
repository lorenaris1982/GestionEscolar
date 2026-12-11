
package ar.codigomariano.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import ar.codigomariano.ejemplo1.domain.HistorialPerfilUsuario;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.repository.HistorialPerfilUsuarioRepository;

@Service
public class HistorialPerfilUsuarioService {

    private final HistorialPerfilUsuarioRepository historialRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public HistorialPerfilUsuarioService(
            HistorialPerfilUsuarioRepository historialRepository) {
        this.historialRepository = historialRepository;
    }

    @Transactional
    public void registrarMovimiento(
            PerfilUsuario perfil,
            String accion,
            String responsableDni,
            String responsableRol) {

        if (perfil == null || perfil.getIdentidadUsuario() == null) {
            throw new IllegalArgumentException(
                    "No se puede registrar el historial sin un perfil y su identidad.");
        }

        if (accion == null || accion.isBlank()
                || responsableDni == null || responsableDni.isBlank()
                || responsableRol == null || responsableRol.isBlank()) {

            throw new IllegalArgumentException(
                    "Faltan datos para registrar el movimiento.");
        }

        // Fuerza a Hibernate a guardar los cambios pendientes
        // y obtener el ID del perfil antes de registrar el historial.
        entityManager.flush();

        Long institucionId = null;
        String nombreInstitucion = null;

        if (perfil.getInstitucion() != null) {
            institucionId = perfil.getInstitucion().getId();
            nombreInstitucion = perfil.getInstitucion().getNombre();
        }

        Long sedeId = null;
        String nombreSede = null;

        if (perfil.getSede() != null) {
            sedeId = perfil.getSede().getId();
            nombreSede = perfil.getSede().getNombre();
        }

        if (perfil.getId() == null) {
            throw new IllegalStateException(
                    "No se pudo obtener el identificador del perfil.");
        }

        HistorialPerfilUsuario movimiento = new HistorialPerfilUsuario(
                perfil.getIdentidadUsuario().getId(),
                perfil.getIdentidadUsuario().getDni(),
                perfil.getIdentidadUsuario().getNombre(),
                perfil.getIdentidadUsuario().getApellido(),
                perfil.getId(),
                perfil.getRol().name(),
                accion,
                institucionId,
                nombreInstitucion,
                sedeId,
                nombreSede,
                LocalDateTime.now(),
                responsableDni,
                responsableRol
        );

        historialRepository.save(movimiento);
    }
}
