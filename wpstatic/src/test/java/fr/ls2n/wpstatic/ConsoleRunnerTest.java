package fr.ls2n.wpstatic;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;

class ConsoleRunnerTest {

    private final ExportService exportService = mock(ExportService.class);
    private final CsvSiteReader reader = mock(CsvSiteReader.class);
    private final ConsoleRunner runner = new ConsoleRunner(exportService, reader);

    @Test
    void continueApresUnEchec() throws Exception {
        var a = new Site("https://a.fr/", "export/a");
        var b = new Site("https://b.fr/", "export/b");
        when(reader.readSites("sites.csv")).thenReturn(List.of(a, b));
        when(exportService.exportSite(a)).thenReturn(new ResultatExport(a, false, Duration.ZERO));
        when(exportService.exportSite(b)).thenReturn(new ResultatExport(b, true, Duration.ZERO));

        runner.run();

        verify(exportService).exportSite(a);
        verify(exportService).exportSite(b);
    }

    @Test
    void utiliseLeCsvPasseEnArgument() throws Exception {
        when(reader.readSites("autre.csv")).thenReturn(List.of());

        runner.run("autre.csv");

        verify(reader).readSites("autre.csv");
    }
}