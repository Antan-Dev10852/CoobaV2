package antan.cooba.config;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigValuesTest {
    @Test
    void intClampReportsChange() {
        List<String> report = new ArrayList<>();
        assertEquals(1200, ConfigValues.clamp(5000, 1, 1200, "general.interval", report));
        assertEquals(1, report.size());
        assertTrue(report.get(0).contains("general.interval"));
    }

    @Test
    void intClampIsQuietWhenValid() {
        List<String> report = new ArrayList<>();
        assertEquals(5, ConfigValues.clamp(5, 1, 1200, "x", report));
        assertTrue(report.isEmpty());
    }

    @Test
    void doubleClampHandlesNaNAndInfinity() {
        assertEquals(0.5, ConfigValues.clamp(Double.NaN, 0.0, 1.0, 0.5));
        assertEquals(0.5, ConfigValues.clamp(Double.POSITIVE_INFINITY, 0.0, 1.0, 0.5));
        assertEquals(1.0, ConfigValues.clamp(7.0, 0.0, 1.0, 0.5));
    }

    @Test
    void abilitiesAreNormalizedAndBadEntriesReported() {
        List<String> report = new ArrayList<>();
        List<String> result = ConfigValues.abilities(java.util.Arrays.asList("Arena Trap", "  ", "arenatrap"), "p", report);
        assertEquals(List.of("arenatrap"), result);
        assertFalse(report.isEmpty());
    }

    @Test
    void abilityMapDropsEmptyEntries() {
        Map<String, String> input = new LinkedHashMap<>();
        input.put("Flash Fire", "Fire");
        input.put("", "water");
        input.put("static", " ");
        List<String> report = new ArrayList<>();
        Map<String, String> result = ConfigValues.abilityMap(input, "p", report);
        assertEquals(Map.of("flashfire", "fire"), result);
        assertEquals(2, report.size());
    }

    @Test
    void abilityDoublesClampPerEntry() {
        Map<String, Double> input = new LinkedHashMap<>();
        input.put("No Guard", 0.0001);
        input.put("static", 2.0);
        List<String> report = new ArrayList<>();
        Map<String, Double> result = ConfigValues.abilityDoubles(input, 0.01, 10.0, "p", report);
        assertEquals(0.01, result.get("noguard").doubleValue());
        assertEquals(2.0, result.get("static").doubleValue());
        assertEquals(1, report.size());
    }

    @Test
    void choiceAcceptsAllowedValuesCaseInsensitively() {
        List<String> report = new ArrayList<>();
        assertEquals("spawn", ConfigValues.choice(" Spawn ", "capture", List.of("spawn", "capture"), "p", report));
        assertTrue(report.isEmpty());
    }

    @Test
    void choiceFallsBackAndReports() {
        List<String> report = new ArrayList<>();
        assertEquals("capture", ConfigValues.choice("never", "capture", List.of("spawn", "capture"), "synchronize.trigger", report));
        assertEquals(1, report.size());
        assertTrue(report.get(0).contains("synchronize.trigger"));
    }
}
