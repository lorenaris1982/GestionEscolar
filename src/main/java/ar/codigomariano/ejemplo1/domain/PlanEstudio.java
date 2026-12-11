
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(
    name = "plan_estudio",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_plan_oferta_carrera_codigo_version",
            columnNames = {
                "oferta_educativa_id",
                "carrera_id",
                "codigo",
                "version"
            }
        )
    }
)
public class PlanEstudio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 50)
    private String codigo;

    @Column(nullable = false)
    private Integer version = 1;

    @Column(name = "fecha_vigencia_desde")
    private LocalDate fechaVigenciaDesde;

    @Column(name = "fecha_vigencia_hasta")
    private LocalDate fechaVigenciaHasta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoPlanEstudio estado = EstadoPlanEstudio.BORRADOR;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oferta_educativa_id", nullable = false)
    private OfertaEducativa ofertaEducativa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carrera_id")
    private Carrera carrera;

    @Column(length = 1000)
    private String descripcion;

    protected PlanEstudio() {
    }

    public PlanEstudio(
            String nombre,
            String codigo,
            Integer version,
            OfertaEducativa ofertaEducativa,
            Carrera carrera) {

        setOfertaEducativa(ofertaEducativa);
        setCarrera(carrera);
        setNombre(nombre);
        setCodigo(codigo);
        setVersion(version);
        setEstado(EstadoPlanEstudio.BORRADOR);
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre del plan de estudios es obligatorio."
            );
        }

        if (nombre.trim().length() > 150) {
            throw new IllegalArgumentException(
                "El nombre no puede superar los 150 caracteres."
            );
        }

        this.nombre = nombre.trim();
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {

        if (codigo != null && codigo.trim().length() > 50) {
            throw new IllegalArgumentException(
                "El código no puede superar los 50 caracteres."
            );
        }

        this.codigo = (codigo == null || codigo.isBlank())
                ? null
                : codigo.trim();
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {

        if (version == null || version < 1) {
            throw new IllegalArgumentException(
                "La versión debe ser un número mayor que cero."
            );
        }

        this.version = version;
    }

    public LocalDate getFechaVigenciaDesde() {
        return fechaVigenciaDesde;
    }

    public void setFechaVigenciaDesde(LocalDate fechaVigenciaDesde) {

        if (fechaVigenciaDesde != null
                && fechaVigenciaHasta != null
                && fechaVigenciaHasta.isBefore(fechaVigenciaDesde)) {

            throw new IllegalArgumentException(
                "La fecha de finalización no puede ser anterior al inicio de vigencia."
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
                "La fecha de finalización no puede ser anterior al inicio de vigencia."
            );
        }

        this.fechaVigenciaHasta = fechaVigenciaHasta;
    }

    public EstadoPlanEstudio getEstado() {
        return estado;
    }

    public void setEstado(EstadoPlanEstudio estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                "El estado del plan de estudios es obligatorio."
            );
        }

        this.estado = estado;
    }

    public OfertaEducativa getOfertaEducativa() {
        return ofertaEducativa;
    }

    public void setOfertaEducativa(OfertaEducativa ofertaEducativa) {

        if (ofertaEducativa == null) {
            throw new IllegalArgumentException(
                "La oferta educativa es obligatoria."
            );
        }

        if (carrera != null
                && carrera.getOfertaEducativa() != null
                && !mismaOferta(
                    ofertaEducativa,
                    carrera.getOfertaEducativa())) {

            throw new IllegalArgumentException(
                "La carrera debe pertenecer a la misma oferta educativa del plan."
            );
        }

        this.ofertaEducativa = ofertaEducativa;
    }

    public Carrera getCarrera() {
        return carrera;
    }

    public void setCarrera(Carrera carrera) {

        if (carrera != null) {

            if (ofertaEducativa == null) {
                throw new IllegalArgumentException(
                    "Debe asignar una oferta educativa antes de asignar una carrera."
                );
            }

            if (carrera.getOfertaEducativa() == null
                    || !mismaOferta(
                        ofertaEducativa,
                        carrera.getOfertaEducativa())) {

                throw new IllegalArgumentException(
                    "La carrera debe pertenecer a la misma oferta educativa del plan."
                );
            }
        }

        this.carrera = carrera;
    }

    private boolean mismaOferta(
            OfertaEducativa ofertaA,
            OfertaEducativa ofertaB) {

        if (ofertaA == ofertaB) {
            return true;
        }

        if (ofertaA == null || ofertaB == null
                || ofertaA.getId() == null
                || ofertaB.getId() == null) {
            return false;
        }

        return ofertaA.getId().equals(ofertaB.getId());
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {

        if (descripcion != null && descripcion.length() > 1000) {
            throw new IllegalArgumentException(
                "La descripción no puede superar los 1000 caracteres."
            );
        }

        this.descripcion = (descripcion == null || descripcion.isBlank())
                ? null
                : descripcion.trim();
    }
}
