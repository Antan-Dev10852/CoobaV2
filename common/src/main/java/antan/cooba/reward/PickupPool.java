package antan.cooba.reward;

import antan.cooba.Cooba;
import antan.cooba.config.CoobaConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class PickupPool {
    private static final String RESOURCE = "/data/cooba/loot/eligible_items.txt";
    private static volatile List<ResourceLocation> builtIn;
    private static CoobaConfig.Pickup cachedSettings;
    private static List<Item> cachedItems;

    private PickupPool() {
    }

    public static Optional<Item> pick(CoobaConfig.Pickup settings, RandomSource random) {
        List<Item> items = items(settings);
        if (items.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(items.get(random.nextInt(items.size())));
    }

    public static synchronized void invalidate() {
        cachedSettings = null;
        cachedItems = null;
    }

    private static synchronized List<Item> items(CoobaConfig.Pickup settings) {
        if (settings == cachedSettings && cachedItems != null) {
            return cachedItems;
        }
        Set<ResourceLocation> ids = new LinkedHashSet<>();
        if (settings.useBuiltInItemPool) {
            ids.addAll(builtIn());
        }
        for (String id : settings.additionalItems) {
            ResourceLocation parsed = ResourceLocation.tryParse(id);
            if (parsed != null) {
                ids.add(parsed);
            }
        }
        Set<ResourceLocation> excluded = new HashSet<>();
        for (String id : settings.excludedItems) {
            ResourceLocation parsed = ResourceLocation.tryParse(id);
            if (parsed != null) {
                excluded.add(parsed);
            }
        }
        List<Item> items = new ArrayList<>();
        for (ResourceLocation id : ids) {
            if (!excluded.contains(id)) {
                BuiltInRegistries.ITEM.getOptional(id).filter(item -> item != Items.AIR).ifPresent(items::add);
            }
        }
        cachedSettings = settings;
        cachedItems = items;
        return items;
    }

    private static List<ResourceLocation> builtIn() {
        List<ResourceLocation> cached = builtIn;
        if (cached != null) {
            return cached;
        }
        List<ResourceLocation> loaded = new ArrayList<>();
        try (InputStream stream = PickupPool.class.getResourceAsStream(RESOURCE)) {
            if (stream != null) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                String line;
                while ((line = reader.readLine()) != null) {
                    ResourceLocation id = ResourceLocation.tryParse(line.trim());
                    if (id != null && (id.getNamespace().equals("minecraft") || id.getNamespace().equals("cobblemon"))) {
                        loaded.add(id);
                    }
                }
            } else {
                Cooba.LOGGER.warn("Missing resource {}", RESOURCE);
            }
        } catch (IOException exception) {
            Cooba.LOGGER.error("Could not read {}", RESOURCE, exception);
        }
        builtIn = loaded;
        return loaded;
    }
}
