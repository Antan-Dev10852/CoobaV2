package antan.cooba.neoforge;

import antan.cooba.Cooba;
import antan.cooba.command.CoobaCommands;
import antan.cooba.event.CoobaEvents;
import antan.cooba.neoforge.platform.NeoForgePlatform;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(Cooba.MOD_ID)
public final class CoobaNeoForge {
    public CoobaNeoForge() {
        Cooba.init(new NeoForgePlatform());
        NeoForge.EVENT_BUS.addListener(CoobaNeoForge::onServerStarted);
        NeoForge.EVENT_BUS.addListener(CoobaNeoForge::onServerStopped);
        NeoForge.EVENT_BUS.addListener(CoobaNeoForge::onServerTick);
        NeoForge.EVENT_BUS.addListener(CoobaNeoForge::onRegisterCommands);
    }

    private static void onServerStarted(ServerStartedEvent event) {
        CoobaEvents.serverStarted(event.getServer());
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        CoobaEvents.serverStopped();
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        CoobaEvents.serverTick(event.getServer());
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        CoobaCommands.register(event.getDispatcher());
    }
}
