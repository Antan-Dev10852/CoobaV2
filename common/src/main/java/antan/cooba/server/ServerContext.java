package antan.cooba.server;

import net.minecraft.server.MinecraftServer;

import java.util.Optional;

public final class ServerContext {
    private static volatile MinecraftServer current;

    private ServerContext() {
    }

    public static void set(MinecraftServer server) {
        current = server;
    }

    public static void clear() {
        current = null;
    }

    public static Optional<MinecraftServer> get() {
        return Optional.ofNullable(current);
    }
}
