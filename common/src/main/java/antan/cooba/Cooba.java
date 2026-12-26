package antan.cooba;

import antan.cooba.cobblemon.CobblemonHooks;
import antan.cooba.compat.CompatibilityGuard;
import antan.cooba.config.CoobaConfig;
import antan.cooba.config.CoobaConfigLoader;
import antan.cooba.config.ConfigGuide;
import antan.cooba.platform.CoobaPlatform;
import antan.cooba.reward.PickupPool;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class Cooba {
    public static final String MOD_ID = "cooba";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static CoobaPlatform platform;
    private static CoobaConfig config = new CoobaConfig();
    private static boolean initialized;

    private Cooba() {
    }

    public static synchronized void init(CoobaPlatform loaderPlatform) {
        if (initialized) {
            return;
        }
        initialized = true;
        platform = loaderPlatform;
        ConfigGuide.write(platform.configDirectory().resolve(MOD_ID + ".config-guide.txt"));
        reloadConfig();
        CompatibilityGuard.check();
        CobblemonHooks.register();
        LOGGER.info("Initialized on {}", platform.loaderName());
    }

    public static synchronized CoobaConfigLoader.Result reloadConfig() {
        CoobaConfigLoader.Result result = CoobaConfigLoader.loadWithReport(configFile(), config);
        if (!result.failed()) {
            config = result.config();
            PickupPool.invalidate();
        }
        return result;
    }

    public static CoobaPlatform platform() {
        if (platform == null) {
            throw new IllegalStateException("Cooba has not been initialized");
        }
        return platform;
    }

    public static CoobaConfig config() {
        return config;
    }

    public static Path configFile() {
        return platform().configDirectory().resolve(MOD_ID + ".json");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
