
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.TipoGestionInstitucion;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.OrganizacionRepository;

@Service
public class InstitucionService {

    private final InstitucionRepository institucionRepository;
    private final OrganizacionRepository organizacionRepository;

    public InstitucionService(
            InstitucionRepository institucionRepository,
            OrganizacionRepository organizacionRepository) {

        this.institucionRepository = institucionRepository;
        this.organizacionRepository = organizacionRepository;
    }

    @Transactional(readOnly = true)
    public List<Institucion> listarInstituciones() {
        return institucionRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<Institucion> listarInstitucionesPorOrganizacion(
            Long organizacionId) {

        return institucionRepository.findByOrganizacionId(organizacionId);
    }

    @Transactional
    public Institucion registrarInstitucion(
            String nombre,
            String codigoInstitucional,
            TipoGestionInstitucion tipoGestion,
            Long organizacionId) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la institución es obligatorio."
            );
        }

        if (tipoGestion == null) {
            throw new IllegalArgumentException(
                    "Debe indicar si la institución es pública o privada."
            );
        }

        Organizacion organizacion = organizacionRepository
                .findById(organizacionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la organización indicada."
                ));

        if (!organizacion.isActiva()) {
            throw new IllegalArgumentException(
                    "No se puede registrar una institución en una organización inactiva."
            );
        }

        Institucion institucion = new Institucion(
                nombre.trim(),
                organizacion,
                tipoGestion
        );

        institucion.setCodigoInstitucional(codigoInstitucional);

        return institucionRepository.save(institucion);
    }

    @Transactional
    public Institucion suspenderInstitucion(Long institucionId) {

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la institución indicada."
                ));

        institucion.setActiva(false);

        return institucionRepository.save(institucion);
    }

    @Transactional
    public Institucion reactivarInstitucion(Long institucionId) {

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la institución indicada."
                ));

        institucion.setActiva(true);

        return institucionRepository.save(institucion);
    }
    
    @Transactional(readOnly = true)
    public List<Organizacion> listarOrganizaciones() {
        return organizacionRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public Institucion buscarPorId(Long institucionId) {

        return institucionRepository.findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la institución indicada."
                ));
    }
    

@Transactional
public Institucion actualizarInstitucion(
        Long institucionId,
        String nombre,
        String codigoInstitucional,
        TipoGestionInstitucion tipoGestion) {

    Institucion institucion = buscarPorId(institucionId);

    if (nombre == null || nombre.isBlank()) {
        throw new IllegalArgumentException(
                "El nombre de la institución es obligatorio."
        );
    }

    if (tipoGestion == null) {
        throw new IllegalArgumentException(
                "Debe indicar el tipo de gestión."
        );
    }

    institucion.setNombre(nombre.trim());
    institucion.setCodigoInstitucional(codigoInstitucional);
    institucion.setTipoGestion(tipoGestion);

    return institucionRepository.save(institucion);
}

}


