
package ar.codigomariano.ejemplo1.domain;

import java.math.BigDecimal;

import jakarta.persistence.*;

@Entity
@Table(
    name = "valor_escala",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_valor_escala_codigo",
            columnNames = {"escala_calificacion_id", "codigo"}
        )
    }
)
public class ValorEscala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escala_calificacion_id", nullable = false)
    private EscalaCalificacion escalaCalificacion;

    @Column(nullable = false, length = 30)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String descripcion;

    @Column(name = "valor_minimo", precision = 7, scale = 2)
    private BigDecimal valorMinimo;

    @Column(name = "valor_maximo", precision = 7, scale = 2)
    private BigDecimal valorMaximo;

    @Column(name = "valor_numerico", precision = 7, scale = 2)
    private BigDecimal valorNumerico;

    @Column(name = "es_aprobado", nullable = false)
    private boolean aprobado;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "orden_visualizacion", nullable = false)
    private Integer ordenVisualizacion;

    protected ValorEscala() {
    }

    public ValorEscala(
            EscalaCalificacion escalaCalificacion,
            String codigo,
            String descripcion,
            BigDecimal valorMinimo,
            BigDecimal valorMaximo,
            BigDecimal valorNumerico,
            boolean aprobado,
            Integer ordenVisualizacion) {

        setEscalaCalificacion(escalaCalificacion);
        setCodigo(codigo);
        setDescripcion(descripcion);
        setRango(valorMinimo, valorMaximo);
        setValorNumerico(valorNumerico);
        setAprobado(aprobado);
        setOrdenVisualizacion(ordenVisualizacion);
    }

    public Long getId() {
        return id;
    }

    public EscalaCalificacion getEscalaCalificacion() {
        return escalaCalificacion;
    }

    public void setEscalaCalificacion(
            EscalaCalificacion escalaCalificacion) {

        if (escalaCalificacion == null) {
            throw new IllegalArgumentException(
                "La escala de calificación es obligatoria."
            );
        }

        this.escalaCalificacion = escalaCalificacion;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                "El código del valor es obligatorio."
            );
        }

        if (codigo.trim().length() > 30) {
            throw new IllegalArgumentException(
                "El código no puede superar los 30 caracteres."
            );
        }

        this.codigo = codigo.trim();
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException(
                "La descripción es obligatoria."
            );
        }

        if (descripcion.trim().length() > 100) {
            throw new IllegalArgumentException(
                "La descripción no puede superar los 100 caracteres."
            );
        }

        this.descripcion = descripcion.trim();
    }

    public BigDecimal getValorMinimo() {
        return valorMinimo;
    }

    public BigDecimal getValorMaximo() {
        return valorMaximo;
    }

    public void setRango(
            BigDecimal valorMinimo,
            BigDecimal valorMaximo) {

        validarValor(valorMinimo, "El valor mínimo");
        validarValor(valorMaximo, "El valor máximo");

        if ((valorMinimo == null) != (valorMaximo == null)) {
            throw new IllegalArgumentException(
                "Para definir un rango se deben informar "
                + "el valor mínimo y el máximo."
            );
        }

        if (valorMinimo != null
                && valorMinimo.compareTo(valorMaximo) > 0) {

            throw new IllegalArgumentException(
                "El valor mínimo no puede superar al máximo."
            );
        }

        this.valorMinimo = valorMinimo;
        this.valorMaximo = valorMaximo;
    }

    public BigDecimal getValorNumerico() {
        return valorNumerico;
    }

    public void setValorNumerico(BigDecimal valorNumerico) {
        validarValor(valorNumerico, "El valor numérico");
        this.valorNumerico = valorNumerico;
    }

    private void validarValor(
            BigDecimal valor,
            String campo) {

        if (valor == null) {
            return;
        }

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                campo + " no puede ser negativo."
            );
        }

        if (valor.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                campo + " no puede tener más de dos decimales."
            );
        }
    }

    /**
     * Comprueba que el valor puntual o el rango
     * respeten la configuración de la institución.
     */
    private void validarLimitesConfiguracion() {

        if (escalaCalificacion == null
                || escalaCalificacion.getConfiguracionEvaluacion() == null) {

            throw new IllegalArgumentException(
                "La escala debe tener una configuración de evaluación."
            );
        }

        ConfiguracionEvaluacion configuracion =
            escalaCalificacion.getConfiguracionEvaluacion();

        if (valorNumerico != null) {
            validarDentroDeLimites(
                valorNumerico,
                configuracion
            );
        }

        if (valorMinimo != null) {
            validarDentroDeLimites(
                valorMinimo,
                configuracion
            );
        }

        if (valorMaximo != null) {
            validarDentroDeLimites(
                valorMaximo,
                configuracion
            );
        }
    }

    private void validarDentroDeLimites(
            BigDecimal valor,
            ConfiguracionEvaluacion configuracion) {

        BigDecimal minima = configuracion.getNotaMinima();
        BigDecimal maxima = configuracion.getNotaMaxima();

        if (minima == null || maxima == null) {
            throw new IllegalArgumentException(
                "La configuración numérica debe tener "
                + "nota mínima y máxima."
            );
        }

        if (valor.compareTo(minima) < 0
                || valor.compareTo(maxima) > 0) {

            throw new IllegalArgumentException(
                "El valor está fuera de los límites "
                + "de la configuración de evaluación."
            );
        }

        if (!configuracion.isPermiteDecimales()
                && valor.stripTrailingZeros().scale() > 0) {

            throw new IllegalArgumentException(
                "La configuración no permite valores decimales."
            );
        }
    }

    /**
     * Validación integral que debe ejecutarse
     * antes de guardar el valor de escala.
     */
    public void validarConfiguracionCompleta() {

        if (escalaCalificacion == null) {
            throw new IllegalArgumentException(
                "La escala de calificación es obligatoria."
            );
        }

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                "El código del valor es obligatorio."
            );
        }

        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException(
                "La descripción es obligatoria."
            );
        }

        if (ordenVisualizacion == null || ordenVisualizacion < 1) {
            throw new IllegalArgumentException(
                "El orden de visualización debe ser mayor que cero."
            );
        }

        ConfiguracionEvaluacion configuracion =
            escalaCalificacion.getConfiguracionEvaluacion();

        if (configuracion == null) {
            throw new IllegalArgumentException(
                "La escala no tiene una configuración asociada."
            );
        }

        if (configuracion.getTipoEscala()
                == TipoEscalaCalificacion.NUMERICA) {

            boolean tieneValorPuntual = valorNumerico != null;

            boolean tieneRango =
                valorMinimo != null && valorMaximo != null;

            if (tieneValorPuntual == tieneRango) {
                throw new IllegalArgumentException(
                    "El valor debe tener una nota puntual "
                    + "o un rango, pero no ambos."
                );
            }

            validarLimitesConfiguracion();

        } else {

            if (valorNumerico != null
                    || valorMinimo != null
                    || valorMaximo != null) {

                throw new IllegalArgumentException(
                    "Las escalas no numéricas no deben "
                    + "contener valores ni rangos numéricos."
                );
            }
        }
    }

    public boolean isAprobado() {
        return aprobado;
    }

    public void setAprobado(boolean aprobado) {
        this.aprobado = aprobado;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Integer getOrdenVisualizacion() {
        return ordenVisualizacion;
    }

    public void setOrdenVisualizacion(Integer ordenVisualizacion) {
        if (ordenVisualizacion == null || ordenVisualizacion < 1) {
            throw new IllegalArgumentException(
                "El orden de visualización debe ser mayor que cero."
            );
        }

        this.ordenVisualizacion = ordenVisualizacion;
    }
}

