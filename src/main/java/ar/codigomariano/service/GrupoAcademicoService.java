
package ar.codigomariano.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.codigomariano.ejemplo1.domain.GrupoAcademico;
import ar.codigomariano.ejemplo1.domain.Institucion;
import ar.codigomariano.ejemplo1.domain.OfertaEducativa;
import ar.codigomariano.ejemplo1.domain.Sede;
import ar.codigomariano.ejemplo1.domain.TipoGrupoAcademico;
import ar.codigomariano.repository.GrupoAcademicoRepository;
import ar.codigomariano.repository.InstitucionRepository;
import ar.codigomariano.repository.OfertaEducativaRepository;
import ar.codigomariano.repository.SedeRepository;

@Service
public class GrupoAcademicoService {

    private final GrupoAcademicoRepository grupoRepository;
    private final OfertaEducativaRepository ofertaRepository;
    private final InstitucionRepository institucionRepository;
    private final SedeRepository sedeRepository;

    public GrupoAcademicoService(
            GrupoAcademicoRepository grupoRepository,
            OfertaEducativaRepository ofertaRepository,
            InstitucionRepository institucionRepository,
            SedeRepository sedeRepository) {

        this.grupoRepository = grupoRepository;
        this.ofertaRepository = ofertaRepository;
        this.institucionRepository = institucionRepository;
        this.sedeRepository = sedeRepository;
    }

    // =====================================================
    // LISTAR GRUPOS DE UNA OFERTA
    // =====================================================

    @Transactional(readOnly = true)
    public List<GrupoAcademico> listarPorOferta(
            Long ofertaEducativaId,
            Long institucionId) {

        obtenerOfertaDeInstitucion(
                ofertaEducativaId,
                institucionId);

        return grupoRepository.findByOfertaEducativaId(
                ofertaEducativaId);
    }

    // =====================================================
    // LISTAR GRUPOS PRINCIPALES
    // =====================================================

    @Transactional(readOnly = true)
    public List<GrupoAcademico> listarGruposPrincipales(
            Long ofertaEducativaId,
            Long institucionId) {

        obtenerOfertaDeInstitucion(
                ofertaEducativaId,
                institucionId);

        return grupoRepository
                .findByOfertaEducativaIdAndGrupoPadreIsNull(
                        ofertaEducativaId);
    }

    // =====================================================
    // LISTAR DIVISIONES DE UN GRUPO
    // =====================================================

    @Transactional(readOnly = true)
    public List<GrupoAcademico> listarHijos(
            Long grupoPadreId,
            Long institucionId) {

        GrupoAcademico padre =
                obtenerGrupoDeInstitucion(
                        grupoPadreId,
                        institucionId);

        return grupoRepository.findByGrupoPadreId(
                padre.getId());
    }

    // =====================================================
    // OBTENER GRUPO
    // =====================================================

    @Transactional(readOnly = true)
    public GrupoAcademico obtenerGrupo(
            Long grupoId,
            Long institucionId) {

        return obtenerGrupoDeInstitucion(
                grupoId,
                institucionId);
    }

    // =====================================================
    // REGISTRAR GRUPO PRINCIPAL
    // =====================================================

    @Transactional
    public GrupoAcademico registrarGrupoPrincipal(
            String nombre,
            String codigo,
            TipoGrupoAcademico tipo,
            String turno,
            Long ofertaEducativaId,
            Long sedeId,
            Long institucionId) {

        validarDatos(nombre, codigo, tipo, turno);

        OfertaEducativa oferta =
                obtenerOfertaDeInstitucion(
                        ofertaEducativaId,
                        institucionId);

        validarOfertaActiva(oferta);

        Sede sede = obtenerSedeValida(
                sedeId,
                oferta,
                institucionId);

        validarCodigoDisponible(
                ofertaEducativaId,
                codigo,
                null);

        GrupoAcademico grupo = new GrupoAcademico(
                nombre.trim(),
                normalizarCodigo(codigo),
                tipo,
                turno,
                oferta,
                sede,
                null);

        grupo.setActivo(true);

        return grupoRepository.save(grupo);
    }

    // =====================================================
    // REGISTRAR DIVISIÓN O SUBGRUPO
    // =====================================================

    @Transactional
    public GrupoAcademico registrarSubgrupo(
            String nombre,
            String codigo,
            TipoGrupoAcademico tipo,
            String turno,
            Long grupoPadreId,
            Long sedeId,
            Long institucionId) {

        validarDatos(nombre, codigo, tipo, turno);

        GrupoAcademico padre =
                obtenerGrupoDeInstitucion(
                        grupoPadreId,
                        institucionId);

        if (!padre.isActivo()) {
            throw new IllegalArgumentException(
                    "El grupo padre se encuentra inactivo.");
        }

        OfertaEducativa oferta = padre.getOfertaEducativa();

        validarOfertaActiva(oferta);

        Sede sede = obtenerSedeValida(
                sedeId,
                oferta,
                institucionId);

        if (padre.getSede() != null
                && (sede == null
                || !padre.getSede().getId().equals(sede.getId()))) {

            throw new IllegalArgumentException(
                    "La división debe pertenecer a la misma sede que su grupo padre.");
        }

        validarCodigoDisponible(
                oferta.getId(),
                codigo,
                null);

        GrupoAcademico grupo = new GrupoAcademico(
                nombre.trim(),
                normalizarCodigo(codigo),
                tipo,
                turno,
                oferta,
                sede,
                padre);

        grupo.setActivo(true);

        return grupoRepository.save(grupo);
    }

    // =====================================================
    // EDITAR GRUPO
    // =====================================================

    @Transactional
    public GrupoAcademico editarGrupo(
            Long grupoId,
            String nombre,
            String codigo,
            TipoGrupoAcademico tipo,
            String turno,
            Long sedeId,
            Long institucionId) {

        validarDatos(nombre, codigo, tipo, turno);

        GrupoAcademico grupo =
                obtenerGrupoDeInstitucion(
                        grupoId,
                        institucionId);

        validarCodigoDisponible(
                grupo.getOfertaEducativa().getId(),
                codigo,
                grupoId);

        Sede sede = obtenerSedeValida(
                sedeId,
                grupo.getOfertaEducativa(),
                institucionId);

        if (grupo.getGrupoPadre() != null
                && grupo.getGrupoPadre().getSede() != null
                && (sede == null
                || !grupo.getGrupoPadre().getSede()
                        .getId().equals(sede.getId()))) {

            throw new IllegalArgumentException(
                    "La división debe conservar la sede de su grupo padre.");
        }

        grupo.setNombre(nombre.trim());
        grupo.setCodigo(normalizarCodigo(codigo));
        grupo.setTipo(tipo);
        grupo.setTurno(turno);
        grupo.setSede(sede);

        return grupoRepository.save(grupo);
    }

    // =====================================================
    // DESACTIVAR GRUPO
    // =====================================================

    @Transactional
    public void desactivarGrupo(
            Long grupoId,
            Long institucionId) {

        GrupoAcademico grupo =
                obtenerGrupoDeInstitucion(
                        grupoId,
                        institucionId);

        if (!grupo.isActivo()) {
            throw new IllegalArgumentException(
                    "El grupo ya se encuentra inactivo.");
        }

        List<GrupoAcademico> hijos =
                grupoRepository.findByGrupoPadreIdAndActivoTrue(
                        grupoId);

        if (!hijos.isEmpty()) {
            throw new IllegalArgumentException(
                    "No se puede desactivar el grupo porque tiene divisiones activas.");
        }

        grupo.setActivo(false);

        grupoRepository.save(grupo);
    }

    // =====================================================
    // REACTIVAR GRUPO
    // =====================================================

    @Transactional
    public void reactivarGrupo(
            Long grupoId,
            Long institucionId) {

        GrupoAcademico grupo =
                obtenerGrupoDeInstitucion(
                        grupoId,
                        institucionId);

        if (grupo.isActivo()) {
            throw new IllegalArgumentException(
                    "El grupo ya se encuentra activo.");
        }

        if (grupo.getGrupoPadre() != null
                && !grupo.getGrupoPadre().isActivo()) {

            throw new IllegalArgumentException(
                    "No se puede reactivar una división cuyo grupo padre está inactivo.");
        }

        validarOfertaActiva(grupo.getOfertaEducativa());

        grupo.setActivo(true);

        grupoRepository.save(grupo);
    }

    // =====================================================
    // VALIDAR DATOS
    // =====================================================

    private void validarDatos(
            String nombre,
            String codigo,
            TipoGrupoAcademico tipo,
            String turno) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del grupo es obligatorio.");
        }

        if (nombre.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 150 caracteres.");
        }

        normalizarCodigo(codigo);

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "El tipo de grupo es obligatorio.");
        }

        if (turno != null && turno.trim().length() > 30) {
            throw new IllegalArgumentException(
                    "El turno no puede superar los 30 caracteres.");
        }
    }

    // =====================================================
    // NORMALIZAR CÓDIGO
    // =====================================================

    private String normalizarCodigo(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        String resultado = codigo.trim();

        if (resultado.length() > 50) {
            throw new IllegalArgumentException(
                    "El código no puede superar los 50 caracteres.");
        }

        return resultado;
    }

    // =====================================================
    // VALIDAR CÓDIGO DISPONIBLE
    // =====================================================

    private void validarCodigoDisponible(
            Long ofertaEducativaId,
            String codigo,
            Long grupoIdActual) {

        String codigoNormalizado = normalizarCodigo(codigo);

        if (codigoNormalizado == null) {
            return;
        }

        boolean existe = grupoRepository
                .existsByOfertaEducativaIdAndCodigoIgnoreCase(
                        ofertaEducativaId,
                        codigoNormalizado);

        if (!existe) {
            return;
        }

        if (grupoIdActual != null) {

            GrupoAcademico actual = grupoRepository
                    .findById(grupoIdActual)
                    .orElse(null);

            if (actual != null
                    && actual.getCodigo() != null
                    && actual.getCodigo().equalsIgnoreCase(
                            codigoNormalizado)) {
                return;
            }
        }

        throw new IllegalArgumentException(
                "Ya existe un grupo con ese código en la oferta educativa.");
    }

    // =====================================================
    // OBTENER GRUPO DE LA INSTITUCIÓN
    // =====================================================

    private GrupoAcademico obtenerGrupoDeInstitucion(
            Long grupoId,
            Long institucionId) {

        if (grupoId == null) {
            throw new IllegalArgumentException(
                    "El grupo académico es obligatorio.");
        }

        GrupoAcademico grupo = grupoRepository.findById(grupoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El grupo académico no existe."));

        if (grupo.getOfertaEducativa() == null
                || grupo.getOfertaEducativa().getInstitucion() == null
                || !institucionId.equals(
                        grupo.getOfertaEducativa()
                                .getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "El grupo académico no pertenece a tu institución.");
        }

        obtenerInstitucionActiva(institucionId);

        return grupo;
    }

    // =====================================================
    // OBTENER OFERTA DE LA INSTITUCIÓN
    // =====================================================

    private OfertaEducativa obtenerOfertaDeInstitucion(
            Long ofertaEducativaId,
            Long institucionId) {

        obtenerInstitucionActiva(institucionId);

        if (ofertaEducativaId == null) {
            throw new IllegalArgumentException(
                    "La oferta educativa es obligatoria.");
        }

        OfertaEducativa oferta = ofertaRepository
                .findById(ofertaEducativaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La oferta educativa no existe."));

        if (oferta.getInstitucion() == null
                || !institucionId.equals(
                        oferta.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La oferta educativa no pertenece a tu institución.");
        }

        if (oferta.getSede() != null
                && (!oferta.getSede().isActiva()
                || oferta.getSede().getInstitucion() == null
                || !institucionId.equals(
                        oferta.getSede().getInstitucion().getId()))) {

            throw new IllegalArgumentException(
                    "La sede de la oferta educativa no está disponible.");
        }

        return oferta;
    }

    // =====================================================
    // OBTENER SEDE VÁLIDA
    // =====================================================

    private Sede obtenerSedeValida(
            Long sedeId,
            OfertaEducativa oferta,
            Long institucionId) {

        if (sedeId == null) {

            if (oferta.getSede() != null) {
                return oferta.getSede();
            }

            return null;
        }

        Sede sede = sedeRepository.findById(sedeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La sede no existe."));

        if (!sede.isActiva()
                || sede.getInstitucion() == null
                || !institucionId.equals(
                        sede.getInstitucion().getId())) {

            throw new IllegalArgumentException(
                    "La sede no está activa o no pertenece a tu institución.");
        }

        if (oferta.getSede() != null
                && !oferta.getSede().getId().equals(sedeId)) {

            throw new IllegalArgumentException(
                    "La sede seleccionada no coincide con la sede de la oferta educativa.");
        }

        return sede;
    }

    // =====================================================
    // VALIDAR OFERTA ACTIVA
    // =====================================================

    private void validarOfertaActiva(OfertaEducativa oferta) {

        if (oferta == null || !oferta.isActiva()) {
            throw new IllegalArgumentException(
                    "La oferta educativa se encuentra inactiva.");
        }
    }

    // =====================================================
    // OBTENER INSTITUCIÓN ACTIVA
    // =====================================================

    private Institucion obtenerInstitucionActiva(
            Long institucionId) {

        if (institucionId == null) {
            throw new IllegalArgumentException(
                    "La institución es obligatoria.");
        }

        Institucion institucion = institucionRepository
                .findById(institucionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La institución no existe."));

        if (!institucion.isActiva()) {
            throw new IllegalArgumentException(
                    "La institución se encuentra inactiva.");
        }

        if (institucion.getOrganizacion() == null
                || !institucion.getOrganizacion().isActiva()) {

            throw new IllegalArgumentException(
                    "La organización de la institución está inactiva.");
        }

        return institucion;
    }
}
