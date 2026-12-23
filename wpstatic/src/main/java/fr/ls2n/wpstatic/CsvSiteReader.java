package fr.ls2n.wpstatic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class CsvSiteReader {

    // Lecture du CSV et création d'une liste de sites
    public List<Site> readSites(String csvPath) throws IOException {

        return Files.readAllLines(Path.of(csvPath))
                .stream()
                .skip(1)
                .filter(line -> !line.isBlank())
                .map(line -> {
                    String[] parts = line.split(",");
                    return new Site(parts[0].trim(), parts[1].trim());
                })
                .toList();
    }
}
