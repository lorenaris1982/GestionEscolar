package ar.codigomariano.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.codigomariano.ejemplo1.domain.HistorialInformePedagogico;

@Repository
public interface HistorialInformePedagogicoRepository
        extends JpaRepository<HistorialInformePedagogico, Long> {

    List<HistorialInformePedagogico>
            findByInformeIdOrderByFechaEventoAsc(
                    Long informeId
            );
}