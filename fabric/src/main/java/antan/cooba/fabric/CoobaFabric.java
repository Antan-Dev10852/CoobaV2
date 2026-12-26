package antan.cooba.fabric;

import antan.cooba.Cooba;
import antan.cooba.command.CoobaCommands;
import antan.cooba.event.CoobaEvents;
import antan.cooba.fabric.platform.FabricPlatform;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class CoobaFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Cooba.init(new FabricPlatform());
        ServerLifecycleEvents.SERVER_STARTED.register(CoobaEvents::serverStarted);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> CoobaEvents.serverStopped());
        ServerTickEvents.END_SERVER_TICK.register(CoobaEvents::serverTick);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> CoobaCommands.register(dispatcher));
    }
}
