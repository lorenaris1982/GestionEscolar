
package ar.codigomariano.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ar.codigomariano.ejemplo1.domain.Localidad;
import ar.codigomariano.ejemplo1.domain.Pais;
import ar.codigomariano.ejemplo1.domain.Provincia;
import ar.codigomariano.repository.LocalidadRepository;
import ar.codigomariano.repository.ProvinciaRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

@Service
public class CatalogoGeograficoService {

    private static final String URL_BASE =
            "https://apis.datos.gob.ar/georef/api";

    private static final int MAX_RESULTADOS = 5000;

    private final ProvinciaRepository provinciaRepository;
    private final LocalidadRepository localidadRepository;
    private final EntityManager entityManager;
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient;

    public CatalogoGeograficoService(
            ProvinciaRepository provinciaRepository,
            LocalidadRepository localidadRepository,
            EntityManager entityManager,
            ObjectMapper objectMapper) {

        this.provinciaRepository = provinciaRepository;
        this.localidadRepository = localidadRepository;
        this.entityManager = entityManager;
        this.objectMapper = objectMapper;

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
    }

    @Transactional
    public void importarCatalogoGeografico() {

        Pais argentina = obtenerArgentina();

        System.out.println("Iniciando importación de provincias...");

        Map<String, Provincia> provinciasImportadas =
                importarProvincias(argentina);

        System.out.println(
                "Provincias disponibles: " + provinciasImportadas.size());

        System.out.println("Iniciando importación de localidades...");

        int totalLocalidades = 0;

        for (Map.Entry<String, Provincia> entrada :
                provinciasImportadas.entrySet()) {

            String codigoProvincia = entrada.getKey();
            Provincia provincia = entrada.getValue();

            int importadas = importarLocalidades(
                    codigoProvincia, provincia);

            totalLocalidades += importadas;

            System.out.println(
                    "Provincia: " + provincia.getNombre()
                    + " | Localidades nuevas: " + importadas);
        }

        System.out.println("Importación geográfica finalizada.");
        System.out.println(
                "Total de localidades nuevas: " + totalLocalidades);
    }

    private Pais obtenerArgentina() {

        try {
            return entityManager.createQuery(
                    "SELECT p FROM Pais p WHERE p.codigoIso = :codigo",
                    Pais.class)
                    .setParameter("codigo", "ARG")
                    .getSingleResult();

        } catch (NoResultException e) {
            throw new IllegalStateException(
                    "No existe Argentina en la tabla Pais. "
                    + "Debe inicializarse antes de importar el catálogo.");
        }
    }

    private Map<String, Provincia> importarProvincias(Pais argentina) {

        Map<String, Provincia> resultado = new HashMap<>();

        JsonNode respuesta = consultarGeoref(
                URL_BASE + "/provincias?max=5000&campos=id,nombre");

        JsonNode provinciasJson = respuesta.path("provincias");

        if (!provinciasJson.isArray() || provinciasJson.isEmpty()) {
            throw new IllegalStateException(
                    "Georef no devolvió provincias.");
        }

        for (JsonNode provinciaJson : provinciasJson) {

            String codigo = provinciaJson.path("id").asText();
            String nombre = provinciaJson.path("nombre").asText();

            if (codigo.isBlank() || nombre.isBlank()) {
                continue;
            }

            Optional<Provincia> existente =
                    provinciaRepository.findByCodigoGeoref(codigo);

            Provincia provincia;

            if (existente.isPresent()) {
                provincia = existente.get();
            } else {
                provincia = new Provincia(nombre, argentina, codigo);
                provincia = provinciaRepository.save(provincia);
            }

            resultado.put(codigo, provincia);
        }

        return resultado;
    }

    private int importarLocalidades(
            String codigoProvincia,
            Provincia provincia) {

        int inicio = 0;
        int nuevas = 0;

        while (true) {

            String url = URL_BASE
                    + "/localidades?provincia=" + codigoProvincia
                    + "&max=" + MAX_RESULTADOS
                    + "&inicio=" + inicio
                    + "&campos=id,nombre,provincia.id";

            JsonNode respuesta = consultarGeoref(url);
            JsonNode localidadesJson = respuesta.path("localidades");

            if (!localidadesJson.isArray()) {
                throw new IllegalStateException(
                        "Respuesta inválida de Georef para la provincia "
                        + provincia.getNombre());
            }

            int cantidadRecibida = localidadesJson.size();

            if (cantidadRecibida == 0) {
                break;
            }

            for (JsonNode localidadJson : localidadesJson) {

                String codigo = localidadJson.path("id").asText();
                String nombre = localidadJson.path("nombre").asText();

                String codigoProvinciaRespuesta =
                        localidadJson.path("provincia")
                                .path("id").asText();

                if (codigo.isBlank() || nombre.isBlank()) {
                    continue;
                }

                if (!codigoProvincia.equals(codigoProvinciaRespuesta)) {
                    continue;
                }

                if (localidadRepository
                        .findByCodigoGeoref(codigo).isPresent()) {
                    continue;
                }

                Localidad localidad = new Localidad(
                        nombre, provincia, codigo);

                localidadRepository.save(localidad);
                nuevas++;
            }

            inicio += cantidadRecibida;

            if (cantidadRecibida < MAX_RESULTADOS) {
                break;
            }
        }

        return nuevas;
    }

    private JsonNode consultarGeoref(String url) {

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                        "Georef respondió con código HTTP "
                        + response.statusCode());
            }

            return objectMapper.readTree(response.body());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Se interrumpió la consulta a Georef.", e);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "No se pudo consultar el servicio Georef.", e);
        }
    }
}

