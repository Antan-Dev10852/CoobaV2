package antan.cooba.preferences;

import antan.cooba.Cooba;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerPreferences {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Set<UUID> MUTED = ConcurrentHashMap.newKeySet();
    private static volatile Path file;

    private PlayerPreferences() {
    }

    private static final class Data {
        List<String> mutedMessages = new ArrayList<>();
    }

    public static void load(MinecraftServer server) {
        Path path = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve("cooba_preferences.json");
        file = path;
        MUTED.clear();
        if (!Files.isRegularFile(path)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            Data data = GSON.fromJson(reader, Data.class);
            if (data != null && data.mutedMessages != null) {
                for (String value : data.mutedMessages) {
                    try {
                        MUTED.add(UUID.fromString(value));
                    } catch (IllegalArgumentException exception) {
                        Cooba.LOGGER.warn("Ignoring invalid player id '{}' in {}", value, path.getFileName());
                    }
                }
            }
        } catch (IOException | RuntimeException exception) {
            Cooba.LOGGER.warn("Could not read {}, leaving the file untouched", path, exception);
            file = null;
        }
    }

    public static void unload() {
        save();
        MUTED.clear();
        file = null;
    }

    public static boolean messagesEnabled(UUID playerId) {
        return !MUTED.contains(playerId);
    }

    public static void setMessagesEnabled(UUID playerId, boolean enabled) {
        if (enabled) {
            MUTED.remove(playerId);
        } else {
            MUTED.add(playerId);
        }
        save();
    }

    private static void save() {
        Path path = file;
        if (path == null) {
            return;
        }
        Data data = new Data();
        for (UUID id : MUTED) {
            data.mutedMessages.add(id.toString());
        }
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            Cooba.LOGGER.warn("Could not write {}", path, exception);
        }
    }
}
