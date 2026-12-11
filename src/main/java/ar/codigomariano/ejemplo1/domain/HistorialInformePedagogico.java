package ar.codigomariano.ejemplo1.domain;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "historial_informe_pedagogico")
public class HistorialInformePedagogico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "informe_pedagogico_id", nullable = false)
    private InformePedagogico informe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "perfil_usuario_id", nullable = false)
    private PerfilUsuario perfilResponsable;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento", nullable = false, length = 30)
    private TipoEventoInformePedagogico tipoEvento;

    @Column(nullable = false, length = 3000)
    private String observaciones;

    @Column(name = "fecha_evento", nullable = false)
    private LocalDateTime fechaEvento;

    protected HistorialInformePedagogico() {
    }

    public HistorialInformePedagogico(
            InformePedagogico informe,
            PerfilUsuario perfilResponsable,
            TipoEventoInformePedagogico tipoEvento,
            String observaciones,
            LocalDateTime fechaEvento) {

        if (informe == null) {
            throw new IllegalArgumentException(
                    "El informe es obligatorio."
            );
        }

        if (perfilResponsable == null) {
            throw new IllegalArgumentException(
                    "El responsable del evento es obligatorio."
            );
        }

        if (tipoEvento == null) {
            throw new IllegalArgumentException(
                    "El tipo de evento es obligatorio."
            );
        }

        if (observaciones == null || observaciones.isBlank()) {
            throw new IllegalArgumentException(
                    "Las observaciones son obligatorias."
            );
        }

        if (observaciones.trim().length() > 3000) {
            throw new IllegalArgumentException(
                    "Las observaciones no pueden superar los 3000 caracteres."
            );
        }

        if (fechaEvento == null) {
            throw new IllegalArgumentException(
                    "La fecha del evento es obligatoria."
            );
        }

        this.informe = informe;
        this.perfilResponsable = perfilResponsable;
        this.tipoEvento = tipoEvento;
        this.observaciones = observaciones.trim();
        this.fechaEvento = fechaEvento;
    }

    public Long getId() {
        return id;
    }

    public InformePedagogico getInforme() {
        return informe;
    }

    public PerfilUsuario getPerfilResponsable() {
        return perfilResponsable;
    }

    public TipoEventoInformePedagogico getTipoEvento() {
        return tipoEvento;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public LocalDateTime getFechaEvento() {
        return fechaEvento;
    }
}