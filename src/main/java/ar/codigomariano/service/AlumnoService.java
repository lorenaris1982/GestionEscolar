
package ar.codigomariano.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Alumno;
import ar.codigomariano.ejemplo1.domain.IdentidadUsuario;
import ar.codigomariano.ejemplo1.domain.PerfilUsuario;
import ar.codigomariano.ejemplo1.domain.RolUsuario;
import ar.codigomariano.exception.AlumnoInvalidoException;
import ar.codigomariano.exception.AlumnoNoEncontradoException;
import ar.codigomariano.repository.AlumnoRepository;

@Service
public class AlumnoService {

    private final AlumnoRepository alumnoRepository;

    public AlumnoService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    @Transactional
    public Alumno guardar(Alumno alumno) {

        validarAlumno(alumno);

        return alumnoRepository.save(alumno);
    }

    private void validarAlumno(Alumno alumno) {

        if (alumno == null) {
            throw new AlumnoInvalidoException(
                    "El alumno no puede ser null."
            );
        }

        PerfilUsuario perfil = alumno.getPerfilUsuario();

        if (perfil == null) {
            throw new AlumnoInvalidoException(
                    "El alumno debe tener un perfil asignado."
            );
        }

        if (perfil.getRol() != RolUsuario.ALUMNO) {
            throw new AlumnoInvalidoException(
                    "El perfil debe tener el rol ALUMNO."
            );
        }

        if (perfil.getInstitucion() == null) {
            throw new AlumnoInvalidoException(
                    "El perfil debe pertenecer a una institución."
            );
        }

        IdentidadUsuario identidad = perfil.getIdentidadUsuario();

        if (identidad == null) {
            throw new AlumnoInvalidoException(
                    "El perfil debe estar vinculado a una identidad."
            );
        }

        validarIdentidad(identidad);
        validarDatosAcademicos(alumno);
    }

    private void validarIdentidad(IdentidadUsuario identidad) {

        if (identidad.getDni() == null
                || !identidad.getDni().matches("\\d{8}")) {

            throw new AlumnoInvalidoException(
                    "El DNI debe tener exactamente 8 números, sin puntos."
            );
        }

        if (identidad.getNombre() == null
                || identidad.getNombre().isBlank()) {

            throw new AlumnoInvalidoException(
                    "El nombre es obligatorio."
            );
        }

        if (identidad.getApellido() == null
                || identidad.getApellido().isBlank()) {

            throw new AlumnoInvalidoException(
                    "El apellido es obligatorio."
            );
        }

        if (identidad.getMail() == null
                || !identidad.getMail().matches(
                        "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {

            throw new AlumnoInvalidoException(
                    "El mail no tiene un formato válido."
            );
        }

        if (!identidad.getMail().equals(
                identidad.getMail().toLowerCase())) {

            throw new AlumnoInvalidoException(
                    "El mail debe estar escrito completamente en minúsculas."
            );
        }

        validarFechaNacimiento(identidad.getFechaNacimiento());

        if (identidad.getTelefono() == null
                || !identidad.getTelefono().matches("\\d{8,15}")) {

            throw new AlumnoInvalidoException(
                    "El teléfono debe contener entre 8 y 15 números."
            );
        }
    }

    private void validarFechaNacimiento(String fecha) {

        if (fecha == null || !fecha.matches("\\d{2}/\\d{2}/\\d{4}")) {
            throw new AlumnoInvalidoException(
                    "La fecha de nacimiento debe tener el formato DD/MM/AAAA."
            );
        }

        try {
            DateTimeFormatter formato = DateTimeFormatter
                    .ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

            LocalDate nacimiento = LocalDate.parse(fecha, formato);

            if (nacimiento.isAfter(LocalDate.now())) {
                throw new AlumnoInvalidoException(
                        "La fecha de nacimiento no puede ser futura."
                );
            }

        } catch (DateTimeParseException e) {
            throw new AlumnoInvalidoException(
                    "La fecha de nacimiento no es válida."
            );
        }
    }

    private void validarDatosAcademicos(Alumno alumno) {

        if (alumno.getNumeroLegajo() == null
                || alumno.getNumeroLegajo().isBlank()) {

            throw new AlumnoInvalidoException(
                    "El número de legajo es obligatorio."
            );
        }

        if (alumno.getCurso() == null || alumno.getCurso().isBlank()) {
            throw new AlumnoInvalidoException(
                    "El curso es obligatorio."
            );
        }

        if (alumno.getDivision() == null
                || alumno.getDivision().isBlank()) {

            throw new AlumnoInvalidoException(
                    "La división es obligatoria."
            );
        }

        if (alumno.getTurno() == null || alumno.getTurno().isBlank()) {
            throw new AlumnoInvalidoException(
                    "El turno es obligatorio."
            );
        }
    }

    @Transactional(readOnly = true)
    public List<Alumno> listarTodos() {
        return alumnoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Alumno> listarPorInstitucion(Long institucionId) {
        return alumnoRepository
                .findByPerfilUsuarioInstitucionId(institucionId);
    }
    
 // =====================================================
 // BUSCAR ALUMNO POR DNI DENTRO DE UNA INSTITUCIÓN
 // =====================================================

 @Transactional(readOnly = true)
 public Alumno buscarPorDniEInstitucion(
         String dni,
         Long institucionId) {

     if (institucionId == null) {
         throw new IllegalArgumentException(
                 "La institución es obligatoria.");
     }

     if (dni == null || !dni.matches("\\d{8}")) {
         throw new IllegalArgumentException(
                 "El DNI debe tener exactamente 8 números, sin puntos.");
     }

     return alumnoRepository
             .findByPerfilUsuarioInstitucionIdAndPerfilUsuarioIdentidadUsuarioDni(
                     institucionId,
                     dni)
             .orElseThrow(() -> new AlumnoNoEncontradoException(
                     "No se encontró un alumno con ese DNI en esta institución."));
 }
     
    @Transactional(readOnly = true)
    public List<Alumno> listarPorSede(Long sedeId) {

        if (sedeId == null) {
            throw new IllegalArgumentException(
                    "La sede es obligatoria."
            );
        }

        return alumnoRepository.findByPerfilUsuarioSedeId(sedeId);
    }

    @Transactional(readOnly = true)
    public Alumno buscarPorId(Long id) {

        return alumnoRepository.findById(id)
                .orElseThrow(() ->
                        new AlumnoNoEncontradoException(
                                "Alumno no encontrado."
                        ));
    }

    @Transactional(readOnly = true)
    public Alumno buscarPorPerfilId(Long perfilUsuarioId) {

        return alumnoRepository
                .findByPerfilUsuarioId(perfilUsuarioId)
                .orElseThrow(() ->
                        new AlumnoNoEncontradoException(
                                "No se encontró un alumno asociado al perfil seleccionado."
                        ));
    }

    @Transactional
    public Alumno actualizarDatosContacto(
            Long id,
            String mail,
            String telefono) {

        Alumno alumno = buscarPorId(id);

        IdentidadUsuario identidad = alumno.getIdentidadUsuario();

        if (mail == null
                || !mail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {

            throw new AlumnoInvalidoException(
                    "El mail no tiene un formato válido."
            );
        }

        if (!mail.equals(mail.toLowerCase())) {
            throw new AlumnoInvalidoException(
                    "El mail debe estar escrito completamente en minúsculas."
            );
        }

        if (telefono == null || !telefono.matches("\\d{8,15}")) {
            throw new AlumnoInvalidoException(
                    "El teléfono debe contener entre 8 y 15 números."
            );
        }

        identidad.completarDatos(
                identidad.getFechaNacimiento(),
                mail,
                telefono
        );

        return alumno;
    }
    
    @Transactional(readOnly = true)
    public Alumno buscarPorIdEInstitucion(
            Long alumnoId,
            Long institucionId) {

        if (alumnoId == null || institucionId == null) {
            throw new IllegalArgumentException(
                    "El alumno y la institución son obligatorios.");
        }

        Alumno alumno = alumnoRepository
                .findByIdAndPerfilUsuarioInstitucionId(
                        alumnoId,
                        institucionId)
                .orElseThrow(() -> new AlumnoNoEncontradoException(
                        "El alumno no existe o no pertenece a esta institución."));

        if (alumno.getPerfilUsuario() == null
                || !alumno.getPerfilUsuario().isActivo()
                || alumno.getPerfilUsuario().getRol() != RolUsuario.ALUMNO) {

            throw new AlumnoNoEncontradoException(
                    "El perfil del alumno no está activo o no es válido.");
        }

        return alumno;
    }
}

