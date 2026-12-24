package fr.ls2n.wpstatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CsvSiteReaderTest {

    @TempDir
    Path tmp;

    private final CsvSiteReader reader = new CsvSiteReader();

    private List<Site> lire(String contenu) throws IOException {
        Path csv = Files.writeString(tmp.resolve("sites.csv"), contenu);
        return reader.readSites(csv.toString());
    }

    @Test
    void litLesSitesSansLEnTete() throws IOException {
        var sites = lire("url,dossier\nhttps://a.fr/,export/a\nhttps://b.fr/,export/b\n");

        assertEquals(List.of(
                new Site("https://a.fr/", "export/a"),
                new Site("https://b.fr/", "export/b")), sites);
    }

    @Test
    void ignoreLesEspacesEtLesLignesVides() throws IOException {
        var sites = lire("url,dossier\n\n https://a.fr/ , export/a \n   \n");

        assertEquals(List.of(new Site("https://a.fr/", "export/a")), sites);
    }

    @Test
    void renvoieUneListeVideSIlNYAQueLEnTete() throws IOException {
        assertEquals(List.of(), lire("url,dossier\n"));
    }

    @Test
    void echoueSiLeFichierNExistePas() {
        assertThrows(NoSuchFileException.class,
                () -> reader.readSites(tmp.resolve("absent.csv").toString()));
    }
}