package antan.cooba.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AbilityNamesTest {
    @Test
    void normalizeStripsSeparatorsAndCase() {
        assertEquals("arenatrap", AbilityNames.normalize("Arena Trap"));
        assertEquals("vitalspirit", AbilityNames.normalize("vital_spirit"));
        assertEquals("", AbilityNames.normalize(null));
    }

    @Test
    void normalizeAllDropsEmptyAndDuplicates() {
        List<String> result = AbilityNames.normalizeAll(java.util.Arrays.asList("Static", "static", "  ", null, "Pick-up"));
        assertEquals(List.of("static", "pickup"), result);
    }
}
