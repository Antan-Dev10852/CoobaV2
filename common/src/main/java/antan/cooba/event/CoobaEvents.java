package antan.cooba.event;

import antan.cooba.ability.LeadAbilityTracker;
import antan.cooba.diagnostics.MixinDiagnostics;
import antan.cooba.preferences.PlayerPreferences;
import antan.cooba.server.ServerContext;
import net.minecraft.server.MinecraftServer;

public final class CoobaEvents {
    private CoobaEvents() {
    }

    public static void serverStarted(MinecraftServer server) {
        ServerContext.set(server);
        PlayerPreferences.load(server);
        MixinDiagnostics.logStartup();
    }

    public static void serverStopped() {
        ServerContext.clear();
        LeadAbilityTracker.clear();
        PlayerPreferences.unload();
    }

    public static void serverTick(MinecraftServer server) {
        LeadAbilityTracker.tick(server);
    }
}
