package antan.cooba.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CoobaConfigLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("cooba");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private CoobaConfigLoader() {
    }

    public record Result(CoobaConfig config, List<String> report, String error) {
        public boolean failed() {
            return error != null;
        }
    }

    public static Result loadWithReport(Path file, CoobaConfig fallback) {
        CoobaConfig config;
        if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonReader jsonReader = new JsonReader(reader);
                config = GSON.getAdapter(CoobaConfig.class).read(jsonReader);
                if (jsonReader.peek() != JsonToken.END_DOCUMENT) {
                    throw new JsonParseException("Unexpected content after the end of the config at " + jsonReader.getPath());
                }
            } catch (IOException | RuntimeException exception) {
                String message = describe(file, exception);
                LOGGER.error("Could not read config, leaving the file untouched. {}", message);
                return new Result(fallback, List.of(), message);
            }
            if (config == null) {
                String message = file.getFileName() + " is empty";
                LOGGER.error("Could not read config, leaving the file untouched. {}", message);
                return new Result(fallback, List.of(), message);
            }
        } else {
            config = new CoobaConfig();
        }
        List<String> report = config.validate();
        for (String line : report) {
            LOGGER.warn("Config: {}", line);
        }
        save(file, config);
        return new Result(config, report, null);
    }

    public static void save(Path file, CoobaConfig config) {
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, GSON.toJson(config), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            LOGGER.error("Could not write {}", file, exception);
        }
    }

    private static String describe(Path file, Throwable exception) {
        Throwable root = exception;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String detail = root.getMessage() != null ? root.getMessage() : root.getClass().getSimpleName();
        detail = detail.replace("Use JsonReader.setLenient(true) to accept malformed JSON", "Malformed JSON").replaceAll("\\s*See https?://\\S+", "");
        return file.getFileName() + ": " + detail;
    }
}
