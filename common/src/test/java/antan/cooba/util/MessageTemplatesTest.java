package antan.cooba.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MessageTemplatesTest {
    @Test
    void fillReplacesAllPlaceholders() {
        assertEquals("Pikachu picked up Potion.", MessageTemplates.fill("{pokemon} picked up {item}.", "pokemon", "Pikachu", "item", "Potion"));
    }

    @Test
    void fillKeepsUnknownPlaceholders() {
        assertEquals("{other} x", MessageTemplates.fill("{other} {a}", "a", "x"));
    }

    @Test
    void fillHandlesNullTemplate() {
        assertEquals("", MessageTemplates.fill(null, "a", "b"));
    }
}
