package fr.ls2n.wpstatic;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Lance le vrai export.sh sur un mini site local (bash et wget requis, sans Internet). */
class ExportServiceTest {

    @TempDir
    Path tmp;

    private final ExportService service = new ExportService();
    private HttpServer serveur;
    private String url;

    @BeforeEach
    void demarrerServeur() throws IOException {
        serveur = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
        serveur.createContext("/", echange -> {
            byte[] page = "<html><body>Bonjour</body></html>".getBytes();
            echange.getResponseHeaders().set("Content-Type", "text/html");
            echange.sendResponseHeaders(200, page.length);
            echange.getResponseBody().write(page);
            echange.close();
        });
        serveur.start();
        url = "http://127.0.0.1:" + serveur.getAddress().getPort() + "/";
    }

    @AfterEach
    void arreterServeur() {
        serveur.stop(0);
    }

    @Test
    void exporteUnSite() {
        Path sortie = tmp.resolve("site");

        var resultat = service.exportSite(new Site(url, sortie.toString()));

        assertTrue(resultat.succes());
        assertTrue(Files.exists(sortie.resolve("index.html")));
    }

    @Test
    void conserveLAncienExportSiLeSiteNeRepondPlus() {
        Path sortie = tmp.resolve("site");
        var site = new Site(url, sortie.toString());
        service.exportSite(site);
        serveur.stop(0);

        var resultat = service.exportSite(site);

        assertFalse(resultat.succes());
        assertTrue(Files.exists(sortie.resolve("index.html")));
    }

    @Test
    void nEcrasePasUnDossierEtranger() throws IOException {
        Path fichier = Files.writeString(tmp.resolve("important.txt"), "à garder");

        var resultat = service.exportSite(new Site(url, tmp.toString()));

        assertFalse(resultat.succes());
        assertTrue(Files.exists(fichier));
    }
}