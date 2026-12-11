
package ar.codigomariano.ejemplo1.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "configuracion_evaluacion")
public class ConfiguracionEvaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institucion_id", nullable = false)
    private Institucion institucion;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_educativo", nullable = false, length = 30)
    private NivelEducativo nivelEducativo;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_escala", nullable = false, length = 40)
    private TipoEscalaCalificacion tipoEscala;

    @Column(name = "nota_minima", precision = 7, scale = 2)
    private BigDecimal notaMinima;

    @Column(name = "nota_maxima", precision = 7, scale = 2)
    private BigDecimal notaMaxima;

    @Column(name = "nota_aprobacion", precision = 7, scale = 2)
    private BigDecimal notaAprobacion;

    @Column(name = "permite_decimales", nullable = false)
    private boolean permiteDecimales = false;

    @Column(nullable = false)
    private boolean activa = true;

    @Column(name = "fecha_vigencia_desde", nullable = false)
    private LocalDate fechaVigenciaDesde;

    @Column(name = "fecha_vigencia_hasta")
    private LocalDate fechaVigenciaHasta;

    protected ConfiguracionEvaluacion() {
    }

    public ConfiguracionEvaluacion(
            Institucion institucion,
            NivelEducativo nivelEducativo,
            String nombre,
            TipoEscalaCalificacion tipoEscala,
            LocalDate fechaVigenciaDesde) {

        setInstitucion(institucion);
        setNivelEducativo(nivelEducativo);
        setNombre(nombre);
        setTipoEscala(tipoEscala);
        setFechaVigenciaDesde(fechaVigenciaDesde);
    }

    public Long getId() {
        return id;
    }

    public Institucion getInstitucion() {
        return institucion;
    }

    public void setInstitucion(Institucion institucion) {
        if (institucion == null) {
            throw new IllegalArgumentException(
                "La institución es obligatoria."
            );
        }

        this.institucion = institucion;
    }

    public NivelEducativo getNivelEducativo() {
        return nivelEducativo;
    }

    public void setNivelEducativo(NivelEducativo nivelEducativo) {
        if (nivelEducativo == null) {
            throw new IllegalArgumentException(
                "El nivel educativo es obligatorio."
            );
        }

        this.nivelEducativo = nivelEducativo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre de la configuración es obligatorio."
            );
        }

        if (nombre.trim().length() > 150) {
            throw new IllegalArgumentException(
                "El nombre no puede superar los 150 caracteres."
            );
        }

        this.nombre = nombre.trim();
    }

    public TipoEscalaCalificacion getTipoEscala() {
        return tipoEscala;
    }

    public void setTipoEscala(TipoEscalaCalificacion tipoEscala) {
        if (tipoEscala == null) {
            throw new IllegalArgumentException(
                "El tipo de escala es obligatorio."
            );
        }

        validarDatosNumericos(
            tipoEscala,
            notaMinima,
            notaMaxima,
            notaAprobacion,
            permiteDecimales
        );

        this.tipoEscala = tipoEscala;
    }

    public BigDecimal getNotaMinima() {
        return notaMinima;
    }

    public void setNotaMinima(BigDecimal notaMinima) {
        validarValorNumerico(notaMinima, "La nota mínima");

        validarDatosNumericos(
            tipoEscala,
            notaMinima,
            notaMaxima,
            notaAprobacion,
            permiteDecimales
        );

        this.notaMinima = notaMinima;
    }

    public BigDecimal getNotaMaxima() {
        return notaMaxima;
    }

    public void setNotaMaxima(BigDecimal notaMaxima) {
        validarValorNumerico(notaMaxima, "La nota máxima");

        validarDatosNumericos(
            tipoEscala,
            notaMinima,
            notaMaxima,
            notaAprobacion,
            permiteDecimales
        );

        this.notaMaxima = notaMaxima;
    }

    public BigDecimal getNotaAprobacion() {
        return notaAprobacion;
    }

    public void setNotaAprobacion(BigDecimal notaAprobacion) {
        validarValorNumerico(
            notaAprobacion,
            "La nota de aprobación"
        );

        validarDatosNumericos(
            tipoEscala,
            notaMinima,
            notaMaxima,
            notaAprobacion,
            permiteDecimales
        );

        this.notaAprobacion = notaAprobacion;
    }

    private void validarValorNumerico(
            BigDecimal valor,
            String campo) {

        if (valor == null) {
            return;
        }

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                campo + " no puede ser negativa."
            );
        }

        if (valor.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                campo + " no puede tener más de dos decimales."
            );
        }
    }

    private void validarDatosNumericos(
            TipoEscalaCalificacion tipo,
            BigDecimal minima,
            BigDecimal maxima,
            BigDecimal aprobacion,
            boolean permiteDecimales) {

        if (tipo == null) {
            return;
        }

        if (tipo != TipoEscalaCalificacion.NUMERICA) {

            if (minima != null
                    || maxima != null
                    || aprobacion != null) {

                throw new IllegalArgumentException(
                    "Una escala no numérica no debe tener "
                    + "límites ni notas numéricas."
                );
            }

            return;
        }

        validarValorNumerico(minima, "La nota mínima");
        validarValorNumerico(maxima, "La nota máxima");
        validarValorNumerico(
            aprobacion,
            "La nota de aprobación"
        );

        if (!permiteDecimales) {
            validarSinDecimales(minima, "La nota mínima");
            validarSinDecimales(maxima, "La nota máxima");
            validarSinDecimales(
                aprobacion,
                "La nota de aprobación"
            );
        }

        if (minima != null && maxima != null
                && minima.compareTo(maxima) >= 0) {

            throw new IllegalArgumentException(
                "La nota máxima debe ser mayor que la mínima."
            );
        }

        if (aprobacion != null && minima != null
                && aprobacion.compareTo(minima) < 0) {

            throw new IllegalArgumentException(
                "La nota de aprobación no puede ser inferior "
                + "a la mínima."
            );
        }

        if (aprobacion != null && maxima != null
                && aprobacion.compareTo(maxima) > 0) {

            throw new IllegalArgumentException(
                "La nota de aprobación no puede superar "
                + "la máxima."
            );
        }
    }

    private void validarSinDecimales(
            BigDecimal valor,
            String campo) {

        if (valor != null
                && valor.stripTrailingZeros().scale() > 0) {

            throw new IllegalArgumentException(
                campo + " no puede tener decimales "
                + "porque la configuración no los permite."
            );
        }
    }

    /**
     * Validación integral para ejecutar antes de guardar.
     */
    public void validarConfiguracionCompleta() {

        if (institucion == null) {
            throw new IllegalArgumentException(
                "La institución es obligatoria."
            );
        }

        if (nivelEducativo == null) {
            throw new IllegalArgumentException(
                "El nivel educativo es obligatorio."
            );
        }

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre de la configuración es obligatorio."
            );
        }

        if (tipoEscala == null) {
            throw new IllegalArgumentException(
                "El tipo de escala es obligatorio."
            );
        }

        if (fechaVigenciaDesde == null) {
            throw new IllegalArgumentException(
                "La fecha de inicio de vigencia es obligatoria."
            );
        }

        if (fechaVigenciaHasta != null
                && fechaVigenciaHasta.isBefore(fechaVigenciaDesde)) {

            throw new IllegalArgumentException(
                "La fecha de finalización no puede ser anterior "
                + "al inicio."
            );
        }

        if (tipoEscala == TipoEscalaCalificacion.NUMERICA) {

            if (notaMinima == null
                    || notaMaxima == null
                    || notaAprobacion == null) {

                throw new IllegalArgumentException(
                    "Una escala numérica requiere nota mínima, "
                    + "máxima y de aprobación."
                );
            }
        }

        validarDatosNumericos(
            tipoEscala,
            notaMinima,
            notaMaxima,
            notaAprobacion,
            permiteDecimales
        );
    }

    public boolean isPermiteDecimales() {
        return permiteDecimales;
    }

    public void setPermiteDecimales(boolean permiteDecimales) {

        validarDatosNumericos(
            tipoEscala,
            notaMinima,
            notaMaxima,
            notaAprobacion,
            permiteDecimales
        );

        this.permiteDecimales = permiteDecimales;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public LocalDate getFechaVigenciaDesde() {
        return fechaVigenciaDesde;
    }

    public void setFechaVigenciaDesde(LocalDate fechaVigenciaDesde) {

        if (fechaVigenciaDesde == null) {
            throw new IllegalArgumentException(
                "La fecha de inicio de vigencia es obligatoria."
            );
        }

        if (fechaVigenciaHasta != null
                && fechaVigenciaHasta.isBefore(fechaVigenciaDesde)) {

            throw new IllegalArgumentException(
                "La fecha de finalización no puede ser anterior "
                + "al inicio."
            );
        }

        this.fechaVigenciaDesde = fechaVigenciaDesde;
    }

    public LocalDate getFechaVigenciaHasta() {
        return fechaVigenciaHasta;
    }

    public void setFechaVigenciaHasta(LocalDate fechaVigenciaHasta) {

        if (fechaVigenciaHasta != null
                && fechaVigenciaDesde != null
                && fechaVigenciaHasta.isBefore(fechaVigenciaDesde)) {

            throw new IllegalArgumentException(
                "La fecha de finalización no puede ser anterior "
                + "al inicio."
            );
        }

        this.fechaVigenciaHasta = fechaVigenciaHasta;
    }
}

