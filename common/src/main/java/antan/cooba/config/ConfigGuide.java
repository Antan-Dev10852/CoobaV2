package antan.cooba.config;

import antan.cooba.Cooba;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigGuide {
    private static final String RESOURCE = "/data/cooba/config-guide.txt";

    private ConfigGuide() {
    }

    public static void write(Path file) {
        try (InputStream stream = ConfigGuide.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                return;
            }
            String text = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            if (Files.isRegularFile(file) && Files.readString(file, StandardCharsets.UTF_8).equals(text)) {
                return;
            }
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, text, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            Cooba.LOGGER.warn("Could not write the config guide", exception);
        }
    }
}
