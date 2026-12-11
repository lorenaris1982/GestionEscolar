
package ar.codigomariano.ejemplo1.domain;

import jakarta.persistence.*;

@Entity
@Table(
    name = "materia_plan_estudio",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_materia_plan",
            columnNames = {"plan_estudio_id", "materia_id"}
        )
    }
)
public class MateriaPlanEstudio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_estudio_id", nullable = false)
    private PlanEstudio planEstudio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "materia_id", nullable = false)
    private Materia materia;

    @Column(name = "ubicacion_curricular", length = 100)
    private String ubicacionCurricular;

    @Column(name = "carga_horaria_semanal")
    private Integer cargaHorariaSemanal;

    @Column(nullable = false)
    private boolean obligatoria = true;

    @Column(nullable = false)
    private boolean activa = true;

    protected MateriaPlanEstudio() {
    }

    public MateriaPlanEstudio(
            PlanEstudio planEstudio,
            Materia materia,
            String ubicacionCurricular,
            Integer cargaHorariaSemanal,
            boolean obligatoria) {

        setPlanEstudio(planEstudio);
        setMateria(materia);
        setUbicacionCurricular(ubicacionCurricular);
        setCargaHorariaSemanal(cargaHorariaSemanal);
        setObligatoria(obligatoria);
    }

    public Long getId() {
        return id;
    }

    public PlanEstudio getPlanEstudio() {
        return planEstudio;
    }

    public void setPlanEstudio(PlanEstudio planEstudio) {

        if (planEstudio == null) {
            throw new IllegalArgumentException(
                "El plan de estudios es obligatorio."
            );
        }

        this.planEstudio = planEstudio;
    }

    public Materia getMateria() {
        return materia;
    }

    public void setMateria(Materia materia) {

        if (materia == null) {
            throw new IllegalArgumentException(
                "La materia es obligatoria."
            );
        }

        if (planEstudio != null
                && !mismaInstitucion(
                    planEstudio.getOfertaEducativa().getInstitucion(),
                    materia.getInstitucion())) {

            throw new IllegalArgumentException(
                "La materia y el plan deben pertenecer a la misma institución."
            );
        }

        this.materia = materia;
    }

    private boolean mismaInstitucion(
            Institucion institucionA,
            Institucion institucionB) {

        if (institucionA == institucionB) {
            return true;
        }

        if (institucionA == null || institucionB == null
                || institucionA.getId() == null
                || institucionB.getId() == null) {
            return false;
        }

        return institucionA.getId().equals(institucionB.getId());
    }

    public String getUbicacionCurricular() {
        return ubicacionCurricular;
    }

    public void setUbicacionCurricular(String ubicacionCurricular) {

        if (ubicacionCurricular != null
                && ubicacionCurricular.trim().length() > 100) {
            throw new IllegalArgumentException(
                "La ubicación curricular no puede superar los 100 caracteres."
            );
        }

        this.ubicacionCurricular =
                (ubicacionCurricular == null
                || ubicacionCurricular.isBlank())
                ? null
                : ubicacionCurricular.trim();
    }

    public Integer getCargaHorariaSemanal() {
        return cargaHorariaSemanal;
    }

    public void setCargaHorariaSemanal(Integer cargaHorariaSemanal) {

        if (cargaHorariaSemanal != null && cargaHorariaSemanal < 1) {
            throw new IllegalArgumentException(
                "La carga horaria semanal debe ser mayor que cero."
            );
        }

        this.cargaHorariaSemanal = cargaHorariaSemanal;
    }

    public boolean isObligatoria() {
        return obligatoria;
    }

    public void setObligatoria(boolean obligatoria) {
        this.obligatoria = obligatoria;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
