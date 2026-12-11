
package ar.codigomariano.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ar.codigomariano.ejemplo1.domain.HistorialPerfilUsuario;

public interface HistorialPerfilUsuarioRepository
        extends Repository<HistorialPerfilUsuario, Long> {

    HistorialPerfilUsuario save(HistorialPerfilUsuario historial);

    List<HistorialPerfilUsuario> findByInstitucionIdOrderByFechaHoraDesc(
            Long institucionId);

    @Query("""
        SELECT h
        FROM HistorialPerfilUsuario h
        WHERE h.institucionId = :institucionId

        AND (
            :busqueda IS NULL
            OR LOWER(h.dniUsuario) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(h.nombreUsuario) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(h.apellidoUsuario) LIKE LOWER(CONCAT('%', :busqueda, '%'))
        )

        AND (:rol IS NULL OR h.rol = :rol)

        AND (:accion IS NULL OR h.accion = :accion)

        AND (:fechaDesde IS NULL OR h.fechaHora >= :fechaDesde)

        AND (:fechaHasta IS NULL OR h.fechaHora <= :fechaHasta)

        ORDER BY h.fechaHora DESC
        """)
    List<HistorialPerfilUsuario> buscarHistorialInstitucional(
            @Param("institucionId") Long institucionId,
            @Param("busqueda") String busqueda,
            @Param("rol") String rol,
            @Param("accion") String accion,
            @Param("fechaDesde") LocalDateTime fechaDesde,
            @Param("fechaHasta") LocalDateTime fechaHasta
    );
    

@Query("""
    SELECT h
    FROM HistorialPerfilUsuario h
    WHERE (:institucionId IS NULL OR h.institucionId = :institucionId)
    AND (:busqueda IS NULL OR
         LOWER(h.dniUsuario) LIKE LOWER(CONCAT('%', :busqueda, '%'))
         OR LOWER(h.nombreUsuario) LIKE LOWER(CONCAT('%', :busqueda, '%'))
         OR LOWER(h.apellidoUsuario) LIKE LOWER(CONCAT('%', :busqueda, '%')))
    AND (:rol IS NULL OR h.rol = :rol)
    AND (:accion IS NULL OR h.accion = :accion)
    AND (:fechaDesde IS NULL OR h.fechaHora >= :fechaDesde)
    AND (:fechaHasta IS NULL OR h.fechaHora <= :fechaHasta)
    ORDER BY h.fechaHora DESC
""")
List<HistorialPerfilUsuario> buscarHistorialGlobal(
        @Param("institucionId") Long institucionId,
        @Param("busqueda") String busqueda,
        @Param("rol") String rol,
        @Param("accion") String accion,
        @Param("fechaDesde") LocalDateTime fechaDesde,
        @Param("fechaHasta") LocalDateTime fechaHasta);

}
