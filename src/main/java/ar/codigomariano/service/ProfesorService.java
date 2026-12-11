
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.Profesor;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.repository.ProfesorRepository;

@Service
public class ProfesorService {

    private final ProfesorRepository profesorRepository;

    public ProfesorService(ProfesorRepository profesorRepository) {
        this.profesorRepository = profesorRepository;
    }

    @Transactional
    public Profesor guardar(Profesor profesor) {

        if (profesor == null) {
            throw new IllegalArgumentException(
                    "El profesor no puede ser null."
            );
        }

        PerfilUsuario perfil = profesor.getPerfilUsuario();

        if (perfil == null) {
            throw new IllegalArgumentException(
                    "El profesor debe tener un perfil asignado."
            );
        }

        if (perfil.getRol() != RolUsuario.PROFESOR) {
            throw new IllegalArgumentException(
                    "El perfil debe tener el rol PROFESOR."
            );
        }

        if (perfil.getInstitucion() == null) {
            throw new IllegalArgumentException(
                    "El perfil debe pertenecer a una institución."
            );
        }

        IdentidadUsuario identidad = perfil.getIdentidadUsuario();

        if (identidad == null) {
            throw new IllegalArgumentException(
                    "El perfil debe estar vinculado a una identidad."
            );
        }

        if (identidad.getDni() == null
                || !identidad.getDni().matches("\\d{8}")) {
            throw new IllegalArgumentException(
                    "El DNI debe tener exactamente 8 números."
            );
        }

        if (profesor.getEspecialidad() == null
                || profesor.getEspecialidad().isBlank()) {
            throw new IllegalArgumentException(
                    "La especialidad del profesor es obligatoria."
            );
        }

        return profesorRepository.save(profesor);
    }

    @Transactional(readOnly = true)
    public List<Profesor> listarTodos() {
        return profesorRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Profesor> listarPorInstitucion(Long institucionId) {
        return profesorRepository
                .findByPerfilUsuarioInstitucionId(institucionId);
    }

    @Transactional(readOnly = true)
    public Profesor buscarPorId(Long id) {
        return profesorRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Profesor no encontrado."
                        ));
    }

    @Transactional(readOnly = true)
    public Profesor buscarPorPerfilId(Long perfilUsuarioId) {
        return profesorRepository
                .findByPerfilUsuarioId(perfilUsuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se encontró un profesor asociado al perfil seleccionado."
                        ));
    }
}
