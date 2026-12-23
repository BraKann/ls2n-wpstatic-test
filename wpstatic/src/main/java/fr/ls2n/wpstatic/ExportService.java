package fr.ls2n.wpstatic;

import org.springframework.stereotype.Service;
import java.io.IOException; 
import java.time.Duration;  

@Service
public class ExportService {
    
    public ResultatExport exportSite(Site site) {
        long startTime = System.currentTimeMillis();
        boolean success = false;

        // Simulate export logic
        try {
            Process process = new ProcessBuilder("bash", "export.sh", site.url(), site.dossier())
            .inheritIO()   // affiche la sortie de wget dans la console
            .start();
            success = process.waitFor() == 0;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis();
        Duration duration = Duration.ofMillis(endTime - startTime);

        return new ResultatExport(site, success, duration);
    }
}
