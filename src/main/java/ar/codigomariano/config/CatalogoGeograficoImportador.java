
package ar.codigomariano.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import ar.codigomariano.service.CatalogoGeograficoService;

@Component
@ConditionalOnProperty(
        prefix = "app.catalogo-geografico",
        name = "importar-al-iniciar",
        havingValue = "true"
)
public class CatalogoGeograficoImportador implements CommandLineRunner {

    private final CatalogoGeograficoService catalogoGeograficoService;

    public CatalogoGeograficoImportador(
            CatalogoGeograficoService catalogoGeograficoService) {
        this.catalogoGeograficoService = catalogoGeograficoService;
    }

    @Override
    public void run(String... args) {

        System.out.println(
                "Importación del catálogo geográfico habilitada.");

        try {
            catalogoGeograficoService.importarCatalogoGeografico();

            System.out.println(
                    "Catálogo geográfico importado correctamente.");

        } catch (Exception e) {
            System.err.println(
                    "No se pudo completar la importación geográfica: "
                    + e.getMessage());

            e.printStackTrace();
        }
    }
}
