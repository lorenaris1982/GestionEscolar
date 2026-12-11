
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Materia;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.MateriaRepository;

@Service
public class MateriaService {

    private final MateriaRepository materiaRepository;
    private final InstitucionRepository institucionRepository;

    public MateriaService(
            MateriaRepository materiaRepository,
            InstitucionRepository institucionRepository) {

        this.materiaRepository = materiaRepository;
        this.institucionRepository = institucionRepository;
    }

    // =====================================================
    // LISTAR MATERIAS DE LA INSTITUCIÓN
    // =====================================================

    @Transactional(readOnly = true)
    public List<Materia> listarMaterias(Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        return materiaRepository.findByInstitucionId(institucionId);
    }

    // =====================================================
    // LISTAR SOLAMENTE MATERIAS ACTIVAS
    // =====================================================

    @Transactional(readOnly = true)
    public List<Materia> listarMateriasActivas(Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        return materiaRepository
                .findByInstitucionIdAndActivaTrue(institucionId);
    }

    // =====================================================
    // OBTENER UNA MATERIA
    // =====================================================

    @Transactional(readOnly = true)
    public Materia obtenerMateria(
            Long materiaId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        return buscarMateriaDeInstitucion(
                materiaId, institucionId);
    }

    // =====================================================
    // REGISTRAR UNA MATERIA
    // =====================================================

    @Transactional
    public Materia registrarMateria(
            String codigo,
            String nombre,
            Long institucionId) {

        validarNombre(nombre);

        Institucion institucion =
                obtenerInstitucionActiva(institucionId);

        String codigoNormalizado =
                normalizarCodigo(codigo);

        validarCodigoDisponible(
                codigoNormalizado,
                institucionId,
                null
        );

        Materia materia = new Materia(
                codigoNormalizado,
                nombre.trim(),
                institucion
        );

        materia.setActiva(true);

        return materiaRepository.save(materia);
    }

    // =====================================================
    // EDITAR UNA MATERIA
    // =====================================================

    @Transactional
    public Materia editarMateria(
            Long materiaId,
            String codigo,
            String nombre,
            Long institucionId) {

        validarNombre(nombre);

        obtenerInstitucionActiva(institucionId);

        Materia materia = buscarMateriaDeInstitucion(
                materiaId, institucionId);

        String codigoNormalizado =
                normalizarCodigo(codigo);

        validarCodigoDisponible(
                codigoNormalizado,
                institucionId,
                materiaId
        );

        materia.setCodigo(codigoNormalizado);
        materia.setNombre(nombre.trim());

        return materiaRepository.save(materia);
    }

    // =====================================================
    // DESACTIVAR UNA MATERIA
    // =====================================================

    @Transactional
    public void desactivarMateria(
            Long materiaId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        Materia materia = buscarMateriaDeInstitucion(
                materiaId, institucionId);

        if (!materia.isActiva()) {
            throw new IllegalArgumentException(
                    "La materia ya se encuentra inactiva.");
        }

        materia.setActiva(false);

        materiaRepository.save(materia);
    }

    // =====================================================
    // REACTIVAR UNA MATERIA
    // =====================================================

    @Transactional
    public void reactivarMateria(
            Long materiaId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        Materia materia = buscarMateriaDeInstitucion(
                materiaId, institucionId);

        if (materia.isActiva()) {
            throw new IllegalArgumentException(
                    "La materia ya se encuentra activa.");
        }

        materia.setActiva(true);

        materiaRepository.save(materia);
    }

    // =====================================================
    // VALIDAR NOMBRE
    // =====================================================

    private void validarNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la materia es obligatorio.");
        }

        if (nombre.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 150 caracteres.");
        }
    }

    // =====================================================
    // NORMALIZAR CÓDIGO
    // =====================================================

    private String normalizarCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        String codigoNormalizado = codigo.trim();

        if (codigoNormalizado.length() > 50) {
            throw new IllegalArgumentException(
                    "El código no puede superar los 50 caracteres.");
        }

        return codigoNormalizado;
    }

    // =====================================================
    // VALIDAR DISPONIBILIDAD DEL CÓDIGO
    // =====================================================


private void validarCodigoDisponible(
        String codigo,
        Long institucionId,
        Long materiaIdActual) {

    if (codigo == null) {
        return;
    }

    boolean existe = materiaRepository
            .existsByInstitucionIdAndCodigo(
                    institucionId,
                    codigo
            );

    if (!existe) {
        return;
    }

    if (materiaIdActual != null) {

        Materia materiaExistente = materiaRepository
                .findByIdAndInstitucionId(
                        materiaIdActual,
                        institucionId
                )
                .orElse(null);

        if (materiaExistente != null
                && codigo.equals(materiaExistente.getCodigo())) {
            return;
        }
    }

    throw new IllegalArgumentException(
            "Ya existe una materia con ese código en la institución.");
}


    // =====================================================
    // OBTENER INSTITUCIÓN ACTIVA
    // =====================================================

    private Institucion obtenerInstitucionActiva(
            Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "La institución es obligatoria.");
        }

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La institución no existe."));

        if (!institucion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución se encuentra inactiva.");
        }

        if (institucion.getOrganizacion() == null
                || !institucion.getOrganizacion().isActiva()) {

            throw new IllegalArgumentException(
                    "La organización de la institución está inactiva.");
        }

        return institucion;
    }

    // =====================================================
    // VERIFICAR PERTENENCIA DE LA MATERIA
    // =====================================================

    private Materia buscarMateriaDeInstitucion(
            Long materiaId,
            Long institucionId) {

        if (materiaId == null || institucionId == null) {
            throw new IllegalArgumentException(
                    "La materia y la institución son obligatorias.");
        }

        return materiaRepository
                .findByIdAndInstitucionId(
                        materiaId,
                        institucionId
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "La materia no existe o no pertenece a tu institución."));
    }
}
