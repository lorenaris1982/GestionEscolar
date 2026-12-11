
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.Organizacion;
import ar.codigomariano.ejemplo1.domain.Pais;
import ar.codigomariano.repository.OrganizacionRepository;
import ar.codigomariano.repository.PaisRepository;

@Service
public class PaisService {

    private final PaisRepository paisRepository;
    private final OrganizacionRepository organizacionRepository;

    public PaisService(
            PaisRepository paisRepository,
            OrganizacionRepository organizacionRepository) {

        this.paisRepository = paisRepository;
        this.organizacionRepository = organizacionRepository;
    }

    @Transactional
    public void inicializarArgentina() {

        Pais argentina = paisRepository
                .findByCodigoIso("ARG")
                .orElseGet(() ->
                        paisRepository.save(
                                new Pais("Argentina", "ARG")
                        )
                );

        if (!organizacionRepository.existsByPaisId(argentina.getId())) {

            Organizacion organizacion =
                    new Organizacion(
                            "Organización Educativa de Argentina",
                            argentina
                    );

            organizacionRepository.save(organizacion);
        }
    }

    @Transactional
    public Pais habilitarPais(Long paisId) {

        Pais pais = paisRepository.findById(paisId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el país."
                ));

        pais.setActivo(true);

        if (!organizacionRepository.existsByPaisId(paisId)) {

            Organizacion organizacion =
                    new Organizacion(
                            "Organización Educativa de " + pais.getNombre(),
                            pais
                    );

            organizacionRepository.save(organizacion);
        }

        return paisRepository.save(pais);
    }

    @Transactional(readOnly = true)
    public List<Pais> listarPaises() {
        return paisRepository.findAll();
    }
}
