package antan.cooba.config;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoobaConfigLoaderTest {
    private static Path newFile() throws IOException {
        return Files.createTempDirectory("cooba-test").resolve("cooba.json");
    }

    @Test
    void missingFileCreatesDefaults() throws IOException {
        Path file = newFile();
        CoobaConfigLoader.Result result = CoobaConfigLoader.loadWithReport(file, new CoobaConfig());
        assertFalse(result.failed());
        assertTrue(Files.isRegularFile(file));
        assertTrue(result.report().isEmpty());
    }

    @Test
    void validEditsAreLoaded() throws IOException {
        Path file = newFile();
        Files.writeString(file, "{\"general\":{\"abilityCheckIntervalTicks\":20},\"encounter\":{\"typeForceChance\":0.9}}", StandardCharsets.UTF_8);
        CoobaConfigLoader.Result result = CoobaConfigLoader.loadWithReport(file, new CoobaConfig());
        assertFalse(result.failed());
        assertEquals(20, result.config().general.abilityCheckIntervalTicks);
        assertEquals(0.9, result.config().encounter.typeForceChance);
        assertEquals(0.5, result.config().encounter.increasedRateDelayMultiplier);
    }

    @Test
    void typoLeavesTheFileUntouchedAndKeepsTheFallback() throws IOException {
        Path file = newFile();
        String broken = "{\n  \"general\": {\n    \"enabled\": tru\n  }\n}";
        Files.writeString(file, broken, StandardCharsets.UTF_8);
        CoobaConfig fallback = new CoobaConfig();
        fallback.general.abilityCheckIntervalTicks = 42;
        CoobaConfigLoader.Result result = CoobaConfigLoader.loadWithReport(file, fallback);
        assertTrue(result.failed());
        assertEquals(42, result.config().general.abilityCheckIntervalTicks);
        assertEquals(broken, Files.readString(file, StandardCharsets.UTF_8));
        assertTrue(result.error().contains("line 3"));
        assertFalse(result.error().contains("setLenient"));
        assertFalse(Files.exists(file.resolveSibling("cooba.json.broken")));
    }

    @Test
    void wrongTypeIsReportedAsAnError() throws IOException {
        Path file = newFile();
        Files.writeString(file, "{\"general\":{\"abilityCheckIntervalTicks\":\"fast\"}}", StandardCharsets.UTF_8);
        CoobaConfigLoader.Result result = CoobaConfigLoader.loadWithReport(file, new CoobaConfig());
        assertTrue(result.failed());
    }

    @Test
    void emptyFileIsAnErrorAndStaysEmpty() throws IOException {
        Path file = newFile();
        Files.writeString(file, "", StandardCharsets.UTF_8);
        CoobaConfigLoader.Result result = CoobaConfigLoader.loadWithReport(file, new CoobaConfig());
        assertTrue(result.failed());
        assertEquals("", Files.readString(file, StandardCharsets.UTF_8));
    }

    @Test
    void outOfRangeValuesAreCorrectedAndReported() throws IOException {
        Path file = newFile();
        Files.writeString(file, "{\"general\":{\"abilityCheckIntervalTicks\":99999},\"synchronize\":{\"trigger\":\"sometimes\"}}", StandardCharsets.UTF_8);
        CoobaConfigLoader.Result result = CoobaConfigLoader.loadWithReport(file, new CoobaConfig());
        assertFalse(result.failed());
        assertEquals(1200, result.config().general.abilityCheckIntervalTicks);
        assertEquals("capture", result.config().synchronize.trigger);
        assertEquals(2, result.report().size());
        List<String> lines = result.report();
        assertTrue(lines.get(0).contains("abilityCheckIntervalTicks") || lines.get(1).contains("abilityCheckIntervalTicks"));
        String saved = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(saved.contains("\"abilityCheckIntervalTicks\": 1200"));
    }
}
