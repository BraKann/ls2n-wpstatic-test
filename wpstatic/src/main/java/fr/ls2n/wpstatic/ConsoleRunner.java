package fr.ls2n.wpstatic;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ConsoleRunner implements CommandLineRunner {

    private final ExportService exportService;
    private final CsvSiteReader csvSiteReader;

    public ConsoleRunner(ExportService exportService, CsvSiteReader csvSiteReader) {
        this.exportService = exportService;
        this.csvSiteReader = csvSiteReader;
    }

    // Méthode run qui est exécutée au démarrage de l'application
    @Override
    public void run(String... args) throws Exception {
        String csvPath = args.length > 0 ? args[0] : "sites.csv";

        var sites = csvSiteReader.readSites(csvPath);

        // Pour chaque site, on appelle la méthode exportSite et on affiche le résultat de l'exportation
        for (var site : sites) {
            var result = exportService.exportSite(site);
            System.out.printf("Exported site: %s, Success: %b, Duration: %s%n",
                    result.site().url(), result.succes(), result.duree());
        }
    }
    
}
