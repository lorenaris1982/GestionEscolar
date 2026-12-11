
package ar.codigomariano.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.HistorialPerfilUsuario;
import ar.codigomariano.repository.HistorialPerfilUsuarioRepository;

@Service
public class ConsultaHistorialPerfilService {

    private final HistorialPerfilUsuarioRepository historialRepository;

    public ConsultaHistorialPerfilService(
            HistorialPerfilUsuarioRepository historialRepository) {
        this.historialRepository = historialRepository;
    }

    @Transactional(readOnly = true)
    public List<HistorialPerfilUsuario> buscarHistorialInstitucional(
            Long institucionId,
            String busqueda,
            String rol,
            String accion,
            LocalDateTime fechaDesde,
            LocalDateTime fechaHasta) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "La institución es obligatoria para consultar el historial.");
        }

        if (fechaDesde != null && fechaHasta != null
                && fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException(
                    "La fecha desde no puede ser posterior a la fecha hasta.");
        }

        busqueda = normalizar(busqueda);
        rol = normalizar(rol);
        accion = normalizar(accion);

        return historialRepository.buscarHistorialInstitucional(
                institucionId,
                busqueda,
                rol,
                accion,
                fechaDesde,
                fechaHasta
        );
    }
    

@Transactional(readOnly = true)
public List<HistorialPerfilUsuario> buscarHistorialGlobal(
        Long institucionId,
        String busqueda,
        String rol,
        String accion,
        LocalDateTime fechaDesde,
        LocalDateTime fechaHasta) {

    if (fechaDesde != null && fechaHasta != null
            && fechaDesde.isAfter(fechaHasta)) {
        throw new IllegalArgumentException(
                "La fecha desde no puede ser posterior a la fecha hasta."
        );
    }

    busqueda = normalizar(busqueda);
    rol = normalizar(rol);
    accion = normalizar(accion);

    return historialRepository.buscarHistorialGlobal(
            institucionId,
            busqueda,
            rol,
            accion,
            fechaDesde,
            fechaHasta
    );
}


    private String normalizar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
    
}