
package ar.codigomariano.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.ConfiguracionEvaluacion;
import ar.codigomariano.ejemplo1.domain.EscalaCalificacion;
import ar.codigomariano.ejemplo1.domain.TipoEscalaCalificacion;
import ar.codigomariano.ejemplo1.domain.ValorEscala;
import ar.codigomariano.repository.ConfiguracionEvaluacionRepository;
import ar.codigomariano.repository.EscalaCalificacionRepository;
import ar.codigomariano.repository.ValorEscalaRepository;

@Service
@Transactional
public class EscalaCalificacionService {

    private final ConfiguracionEvaluacionRepository configuracionRepository;
    private final EscalaCalificacionRepository escalaRepository;
    private final ValorEscalaRepository valorRepository;

    public EscalaCalificacionService(
            ConfiguracionEvaluacionRepository configuracionRepository,
            EscalaCalificacionRepository escalaRepository,
            ValorEscalaRepository valorRepository) {

        this.configuracionRepository = configuracionRepository;
        this.escalaRepository = escalaRepository;
        this.valorRepository = valorRepository;
    }

    // =====================================================
    // CREAR ESCALA
    // =====================================================

    public EscalaCalificacion crearEscala(
            Long configuracionId,
            String nombre,
            String descripcion,
            Long institucionId) {

        ConfiguracionEvaluacion configuracion =
            obtenerConfiguracion(configuracionId, institucionId);

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre de la escala es obligatorio."
            );
        }

        if (escalaRepository
                .existsByConfiguracionEvaluacionIdAndNombreIgnoreCase(
                    configuracionId,
                    nombre.trim())) {

            throw new IllegalArgumentException(
                "Ya existe una escala con ese nombre."
            );
        }

        EscalaCalificacion escala =
            new EscalaCalificacion(
                configuracion,
                nombre,
                descripcion
            );

        return escalaRepository.save(escala);
    }

    // =====================================================
    // LISTAR ESCALAS
    // =====================================================

    @Transactional(readOnly = true)
    public List<EscalaCalificacion> listarEscalas(
            Long configuracionId,
            Long institucionId) {

        obtenerConfiguracion(configuracionId, institucionId);

        return escalaRepository
            .findByConfiguracionEvaluacionId(configuracionId);
    }
    
 // =====================================================
 // EDITAR ESCALA
 // =====================================================

 public EscalaCalificacion editarEscala(
         Long escalaId,
         String nombre,
         String descripcion,
         Long institucionId) {

     // Verificar que la escala pertenezca a la institución
     EscalaCalificacion escala =
             obtenerEscala(escalaId, institucionId);

     if (nombre == null || nombre.isBlank()) {
         throw new IllegalArgumentException(
                 "El nombre de la escala es obligatorio."
         );
     }

     String nombreNormalizado = nombre.trim();

     // Comprobar que no exista otra escala con el mismo nombre
     boolean nombreDuplicado = escalaRepository
             .findByConfiguracionEvaluacionId(
                     escala.getConfiguracionEvaluacion().getId())
             .stream()
             .anyMatch(otra ->
                     !otra.getId().equals(escalaId)
                     && otra.getNombre().equalsIgnoreCase(nombreNormalizado)
             );

     if (nombreDuplicado) {
         throw new IllegalArgumentException(
                 "Ya existe otra escala con ese nombre en la configuración."
         );
     }

     escala.setNombre(nombreNormalizado);
     escala.setDescripcion(descripcion);

     return escalaRepository.save(escala);
 }

    // =====================================================
    // AGREGAR VALOR A UNA ESCALA
    // =====================================================

    public ValorEscala agregarValor(
            Long escalaId,
            String codigo,
            String descripcion,
            BigDecimal valorMinimo,
            BigDecimal valorMaximo,
            BigDecimal valorNumerico,
            boolean aprobado,
            Integer ordenVisualizacion,
            Long institucionId) {

        EscalaCalificacion escala =
            obtenerEscala(escalaId, institucionId);

        if (valorRepository
                .existsByEscalaCalificacionIdAndCodigoIgnoreCase(
                    escalaId,
                    codigo)) {

            throw new IllegalArgumentException(
                "Ya existe un valor con ese código en la escala."
            );
        }

        ValorEscala valor = new ValorEscala(
            escala,
            codigo,
            descripcion,
            valorMinimo,
            valorMaximo,
            valorNumerico,
            aprobado,
            ordenVisualizacion
        );

        valor.validarConfiguracionCompleta();

        validarSinSuperposicion(valor, escalaId, null);

        return valorRepository.save(valor);
    }
    
 // =====================================================
 // EDITAR VALOR DE UNA ESCALA
 // =====================================================

 public ValorEscala editarValor(
         Long valorId,
         Long escalaId,
         String codigo,
         String descripcion,
         BigDecimal valorMinimo,
         BigDecimal valorMaximo,
         BigDecimal valorNumerico,
         boolean aprobado,
         Integer ordenVisualizacion,
         Long institucionId) {

     // Verificar que la escala pertenezca a la institución
     EscalaCalificacion escala =
             obtenerEscala(escalaId, institucionId);

     // Buscar el valor dentro de esa escala
     ValorEscala valor = valorRepository
             .findByIdAndEscalaCalificacionId(valorId, escalaId)
             .orElseThrow(() -> new IllegalArgumentException(
                     "El valor no existe en esta escala."
             ));

     if (!valor.isActivo()) {
         throw new IllegalArgumentException(
                 "No se puede editar un valor inactivo."
         );
     }

     // Actualizar código y comprobar duplicados
     if (codigo == null || codigo.isBlank()) {
         throw new IllegalArgumentException(
                 "El código del valor es obligatorio."
         );
     }

     String codigoNormalizado = codigo.trim();

     boolean codigoDuplicado = valorRepository
             .findByEscalaCalificacionId(escalaId)
             .stream()
             .anyMatch(otro ->
                     !otro.getId().equals(valorId)
                     && otro.getCodigo().equalsIgnoreCase(codigoNormalizado)
             );

     if (codigoDuplicado) {
         throw new IllegalArgumentException(
                 "Ya existe otro valor con ese código en la escala."
         );
     }

     valor.setCodigo(codigoNormalizado);
     valor.setDescripcion(descripcion);

     // Actualizar el valor puntual o el rango
     valor.setRango(null, null);
     valor.setValorNumerico(null);

     if (valorNumerico != null) {
         valor.setValorNumerico(valorNumerico);
     } else {
         valor.setRango(valorMinimo, valorMaximo);
     }

     valor.setAprobado(aprobado);
     valor.setOrdenVisualizacion(ordenVisualizacion);

     // Validaciones integrales
     valor.validarConfiguracionCompleta();

     // Evitar superposición con otros valores
     validarSinSuperposicion(valor, escalaId, valorId);

     return valorRepository.save(valor);
 }

    // =====================================================
    // LISTAR VALORES
    // =====================================================

    @Transactional(readOnly = true)
    public List<ValorEscala> listarValores(
            Long escalaId,
            Long institucionId) {

        obtenerEscala(escalaId, institucionId);

        return valorRepository
            .findByEscalaCalificacionIdOrderByOrdenVisualizacionAsc(
                escalaId
            );
    }

    // =====================================================
    // DESACTIVAR VALOR
    // =====================================================

    public void desactivarValor(
            Long valorId,
            Long escalaId,
            Long institucionId) {

        obtenerEscala(escalaId, institucionId);

        ValorEscala valor = valorRepository
            .findByIdAndEscalaCalificacionId(valorId, escalaId)
            .orElseThrow(() -> new IllegalArgumentException(
                "El valor no existe en esta escala."
            ));

        valor.setActivo(false);

        valorRepository.save(valor);
    }

    // =====================================================
    // REACTIVAR VALOR
    // =====================================================

    public void reactivarValor(
            Long valorId,
            Long escalaId,
            Long institucionId) {

        EscalaCalificacion escala =
            obtenerEscala(escalaId, institucionId);

        ValorEscala valor = valorRepository
            .findByIdAndEscalaCalificacionId(valorId, escalaId)
            .orElseThrow(() -> new IllegalArgumentException(
                "El valor no existe en esta escala."
            ));

        if (!escala.isActiva()) {
            throw new IllegalArgumentException(
                "No se puede reactivar un valor de una escala inactiva."
            );
        }

        valor.setActivo(true);

        valor.validarConfiguracionCompleta();

        validarSinSuperposicion(valor, escalaId, valorId);

        valorRepository.save(valor);
    }

    // =====================================================
    // VALIDAR RANGOS Y VALORES PUNTUALES
    // =====================================================

    private void validarSinSuperposicion(
            ValorEscala nuevo,
            Long escalaId,
            Long valorIdExcluir) {

        ConfiguracionEvaluacion configuracion =
            nuevo.getEscalaCalificacion()
                .getConfiguracionEvaluacion();

        if (configuracion.getTipoEscala()
                != TipoEscalaCalificacion.NUMERICA) {
            return;
        }

        BigDecimal nuevoMinimo;
        BigDecimal nuevoMaximo;

        if (nuevo.getValorNumerico() != null) {
            nuevoMinimo = nuevo.getValorNumerico();
            nuevoMaximo = nuevo.getValorNumerico();
        } else {
            nuevoMinimo = nuevo.getValorMinimo();
            nuevoMaximo = nuevo.getValorMaximo();
        }

        List<ValorEscala> existentes =
            valorRepository.findByEscalaCalificacionIdAndActivoTrue(
                escalaId
            );

        for (ValorEscala existente : existentes) {

            if (valorIdExcluir != null
                    && existente.getId().equals(valorIdExcluir)) {
                continue;
            }

            BigDecimal existenteMinimo;
            BigDecimal existenteMaximo;

            if (existente.getValorNumerico() != null) {

                existenteMinimo = existente.getValorNumerico();
                existenteMaximo = existente.getValorNumerico();

            } else if (existente.getValorMinimo() != null
                    && existente.getValorMaximo() != null) {

                existenteMinimo = existente.getValorMinimo();
                existenteMaximo = existente.getValorMaximo();

            } else {
                continue;
            }

            boolean seSuperponen =
                nuevoMinimo.compareTo(existenteMaximo) <= 0
                && existenteMinimo.compareTo(nuevoMaximo) <= 0;

            if (seSuperponen) {
                throw new IllegalArgumentException(
                    "El valor o rango se superpone con otro "
                    + "valor activo de la escala."
                );
            }
        }
    }

    // =====================================================
    // OBTENER CONFIGURACIÓN CON CONTROL INSTITUCIONAL
    // =====================================================

    private ConfiguracionEvaluacion obtenerConfiguracion(
            Long configuracionId,
            Long institucionId) {

        ConfiguracionEvaluacion configuracion =
            configuracionRepository.findById(configuracionId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "La configuración de evaluación no existe."
                ));

        if (configuracion.getInstitucion() == null
                || !configuracion.getInstitucion().getId()
                    .equals(institucionId)) {

            throw new IllegalArgumentException(
                "No tenés permisos para administrar "
                + "esta configuración."
            );
        }

        if (!configuracion.isActiva()) {
            throw new IllegalArgumentException(
                "La configuración de evaluación está inactiva."
            );
        }

        if (!configuracion.getInstitucion().isActiva()) {
            throw new IllegalArgumentException(
                "La institución está inactiva."
            );
        }

        configuracion.validarConfiguracionCompleta();

        return configuracion;
    }

    // =====================================================
    // OBTENER ESCALA CON CONTROL INSTITUCIONAL
    // =====================================================

    private EscalaCalificacion obtenerEscala(
            Long escalaId,
            Long institucionId) {

        EscalaCalificacion escala =
            escalaRepository.findById(escalaId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "La escala de calificación no existe."
                ));

        if (escala.getConfiguracionEvaluacion() == null
                || escala.getConfiguracionEvaluacion()
                    .getInstitucion() == null
                || !escala.getConfiguracionEvaluacion()
                    .getInstitucion().getId().equals(institucionId)) {

            throw new IllegalArgumentException(
                "No tenés permisos para administrar esta escala."
            );
        }

        if (!escala.isActiva()) {
            throw new IllegalArgumentException(
                "La escala de calificación está inactiva."
            );
        }

        obtenerConfiguracion(
            escala.getConfiguracionEvaluacion().getId(),
            institucionId
        );

        return escala;
    }
}
