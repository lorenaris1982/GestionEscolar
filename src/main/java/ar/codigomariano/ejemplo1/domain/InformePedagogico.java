
package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "informe_pedagogico",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_informe_inscripcion_profesor",
            columnNames = {"inscripcion_id", "perfil_usuario_id"}
        )
    }
)
public class InformePedagogico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscripcion_id", nullable = false)
    private Inscripcion inscripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_usuario_id", nullable = false)
    private PerfilUsuario perfilUsuario;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(name = "fecha_desde", nullable = false)
    private LocalDate fechaDesde;

    @Column(name = "fecha_hasta", nullable = false)
    private LocalDate fechaHasta;

    @Column(name = "fecha_elaboracion", nullable = false)
    private LocalDateTime fechaElaboracion;

    @Column(length = 3000)
    private String fortalezas;

    @Column(length = 3000)
    private String avances;

    @Column(name = "aspectos_acompanamiento", length = 3000)
    private String aspectosAcompanamiento;

    @Column(length = 3000)
    private String conclusiones;

    @Column(length = 3000)
    private String recomendaciones;

    // ================================================
    // DATOS DE TRAZABILIDAD DE LA APROBACIÓN
    // ================================================

    @Column(name = "fecha_aprobacion")
    private LocalDateTime fechaAprobacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_responsable_aprobacion_id")
    private PerfilUsuario perfilResponsableAprobacion;

    // ================================================
    // DATOS DE TRAZABILIDAD DE LA ENTREGA
    // ================================================

    @Column(name = "fecha_entrega")
    private LocalDateTime fechaEntrega;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "perfil_responsable_entrega_id")
    private PerfilUsuario perfilResponsableEntrega;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoInformePedagogico estado =
            EstadoInformePedagogico.BORRADOR;

    protected InformePedagogico() {
    }

    public InformePedagogico(
            Inscripcion inscripcion,
            PerfilUsuario perfilUsuario,
            String titulo,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            LocalDateTime fechaElaboracion) {

        setInscripcion(inscripcion);
        setPerfilUsuario(perfilUsuario);
        setTitulo(titulo);
        setFechas(fechaDesde, fechaHasta);
        setFechaElaboracion(fechaElaboracion);
    }

    public Long getId() {
        return id;
    }

    public Inscripcion getInscripcion() {
        return inscripcion;
    }

    public void setInscripcion(Inscripcion inscripcion) {

        if (inscripcion == null) {
            throw new IllegalArgumentException(
                    "La inscripción del alumno es obligatoria."
            );
        }

        this.inscripcion = inscripcion;

        if (fechaDesde != null && fechaHasta != null) {
            validarFechasDentroDelPeriodo();
        }
    }

    public PerfilUsuario getPerfilUsuario() {
        return perfilUsuario;
    }

    public void setPerfilUsuario(PerfilUsuario perfilUsuario) {

        if (perfilUsuario == null) {
            throw new IllegalArgumentException(
                    "El perfil responsable del informe es obligatorio."
            );
        }

        this.perfilUsuario = perfilUsuario;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {

        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException(
                    "El título del informe es obligatorio."
            );
        }

        if (titulo.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "El título no puede superar los 150 caracteres."
            );
        }

        this.titulo = titulo.trim();
    }

    public LocalDate getFechaDesde() {
        return fechaDesde;
    }

    public void setFechaDesde(LocalDate fechaDesde) {

        if (fechaDesde == null) {
            throw new IllegalArgumentException(
                    "La fecha de inicio es obligatoria."
            );
        }

        if (fechaHasta != null && fechaHasta.isBefore(fechaDesde)) {
            throw new IllegalArgumentException(
                    "La fecha hasta no puede ser anterior a la fecha desde."
            );
        }

        this.fechaDesde = fechaDesde;

        if (fechaHasta != null && inscripcion != null) {
            validarFechasDentroDelPeriodo();
        }
    }

    public LocalDate getFechaHasta() {
        return fechaHasta;
    }

    public void setFechaHasta(LocalDate fechaHasta) {

        if (fechaHasta == null) {
            throw new IllegalArgumentException(
                    "La fecha de finalización es obligatoria."
            );
        }

        if (fechaDesde != null && fechaHasta.isBefore(fechaDesde)) {
            throw new IllegalArgumentException(
                    "La fecha hasta no puede ser anterior a la fecha desde."
            );
        }

        this.fechaHasta = fechaHasta;

        if (fechaDesde != null && inscripcion != null) {
            validarFechasDentroDelPeriodo();
        }
    }

    public void setFechas(
            LocalDate fechaDesde,
            LocalDate fechaHasta) {

        if (fechaDesde == null || fechaHasta == null) {
            throw new IllegalArgumentException(
                    "Las fechas del informe son obligatorias."
            );
        }

        if (fechaHasta.isBefore(fechaDesde)) {
            throw new IllegalArgumentException(
                    "La fecha hasta no puede ser anterior a la fecha desde."
            );
        }

        this.fechaDesde = fechaDesde;
        this.fechaHasta = fechaHasta;

        if (inscripcion != null) {
            validarFechasDentroDelPeriodo();
        }
    }

    private void validarFechasDentroDelPeriodo() {

        if (inscripcion.getPeriodoLectivo() == null) {
            throw new IllegalArgumentException(
                    "La inscripción debe tener un período lectivo."
            );
        }

        LocalDate inicioPeriodo =
                inscripcion.getPeriodoLectivo().getFechaInicio();

        LocalDate finPeriodo =
                inscripcion.getPeriodoLectivo().getFechaFin();

        if (fechaDesde.isBefore(inicioPeriodo)
                || fechaHasta.isAfter(finPeriodo)) {

            throw new IllegalArgumentException(
                    "Las fechas del informe deben estar comprendidas "
                    + "dentro del período lectivo de la inscripción."
            );
        }
    }

    public LocalDateTime getFechaElaboracion() {
        return fechaElaboracion;
    }

    public void setFechaElaboracion(LocalDateTime fechaElaboracion) {

        if (fechaElaboracion == null) {
            throw new IllegalArgumentException(
                    "La fecha de elaboración es obligatoria."
            );
        }

        this.fechaElaboracion = fechaElaboracion;
    }

    public String getFortalezas() {
        return fortalezas;
    }

    public void setFortalezas(String fortalezas) {
        this.fortalezas = validarTextoOpcional(
                fortalezas, "Las fortalezas"
        );
    }

    public String getAvances() {
        return avances;
    }

    public void setAvances(String avances) {
        this.avances = validarTextoOpcional(
                avances, "Los avances"
        );
    }

    public String getAspectosAcompanamiento() {
        return aspectosAcompanamiento;
    }

    public void setAspectosAcompanamiento(
            String aspectosAcompanamiento) {

        this.aspectosAcompanamiento = validarTextoOpcional(
                aspectosAcompanamiento,
                "Los aspectos de acompañamiento"
        );
    }

    public String getConclusiones() {
        return conclusiones;
    }

    public void setConclusiones(String conclusiones) {
        this.conclusiones = validarTextoOpcional(
                conclusiones, "Las conclusiones"
        );
    }

    public String getRecomendaciones() {
        return recomendaciones;
    }

    public void setRecomendaciones(String recomendaciones) {
        this.recomendaciones = validarTextoOpcional(
                recomendaciones, "Las recomendaciones"
        );
    }

    private String validarTextoOpcional(
            String texto,
            String campo) {

        if (texto == null || texto.isBlank()) {
            return null;
        }

        if (texto.trim().length() > 3000) {
            throw new IllegalArgumentException(
                    campo + " no pueden superar los 3000 caracteres."
            );
        }

        return texto.trim();
    }

    // ================================================
    // APROBACIÓN DEL INFORME
    // ================================================

    public LocalDateTime getFechaAprobacion() {
        return fechaAprobacion;
    }

    public PerfilUsuario getPerfilResponsableAprobacion() {
        return perfilResponsableAprobacion;
    }

    public void registrarAprobacion(
            PerfilUsuario responsable,
            LocalDateTime fecha) {

        if (estado != EstadoInformePedagogico.EN_REVISION) {
            throw new IllegalStateException(
                    "Solamente se pueden aprobar informes en revisión."
            );
        }

        if (fechaAprobacion != null
                || perfilResponsableAprobacion != null) {
            throw new IllegalStateException(
                    "El informe ya tiene registrada una aprobación."
            );
        }

        if (responsable == null || fecha == null) {
            throw new IllegalArgumentException(
                    "El responsable y la fecha de aprobación son obligatorios."
            );
        }

        if (responsable.getRol() != RolUsuario.DIRECTIVO
                || !responsable.isActivo()) {
            throw new IllegalArgumentException(
                    "El responsable de la aprobación debe ser un Directivo activo."
            );
        }

        this.perfilResponsableAprobacion = responsable;
        this.fechaAprobacion = fecha;
        this.estado = EstadoInformePedagogico.APROBADO;
    }

    // ================================================
    // ENTREGA DEL INFORME
    // ================================================

    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }

    public PerfilUsuario getPerfilResponsableEntrega() {
        return perfilResponsableEntrega;
    }

    public void registrarEntrega(
            PerfilUsuario responsable,
            LocalDateTime fecha) {

        if (estado != EstadoInformePedagogico.APROBADO) {
            throw new IllegalStateException(
                    "Solamente se pueden entregar informes aprobados."
            );
        }

        if (fechaEntrega != null || perfilResponsableEntrega != null) {
            throw new IllegalStateException(
                    "El informe ya tiene registrada una entrega."
            );
        }

        if (responsable == null || fecha == null) {
            throw new IllegalArgumentException(
                    "El responsable y la fecha de entrega son obligatorios."
            );
        }

        if (responsable.getRol() != RolUsuario.DIRECTIVO
                || !responsable.isActivo()) {

            throw new IllegalArgumentException(
                    "El responsable de la entrega debe ser un Directivo activo."
            );
        }

        this.perfilResponsableEntrega = responsable;
        this.fechaEntrega = fecha;
        this.estado = EstadoInformePedagogico.ENTREGADO;
    }

    // ================================================
    // ESTADO
    // ================================================

    public EstadoInformePedagogico getEstado() {
        return estado;
    }

    public void setEstado(EstadoInformePedagogico estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado del informe es obligatorio."
            );
        }

        this.estado = estado;
    }
}
