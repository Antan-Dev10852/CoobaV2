package antan.cooba.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CoobaConfig {
    public General general = new General();
    public Encounter encounter = new Encounter();
    public ItemDrop itemDrop = new ItemDrop();
    public Fishing fishing = new Fishing();
    public BattleRewards battleRewards = new BattleRewards();
    public Synchronize synchronize = new Synchronize();
    public Messages messages = new Messages();

    public List<String> validate() {
        List<String> report = new ArrayList<>();
        if (general == null) {
            general = new General();
            report.add("general was missing and was reset");
        }
        if (encounter == null) {
            encounter = new Encounter();
            report.add("encounter was missing and was reset");
        }
        if (itemDrop == null) {
            itemDrop = new ItemDrop();
            report.add("itemDrop was missing and was reset");
        }
        if (fishing == null) {
            fishing = new Fishing();
            report.add("fishing was missing and was reset");
        }
        if (battleRewards == null) {
            battleRewards = new BattleRewards();
            report.add("battleRewards was missing and was reset");
        }
        if (synchronize == null) {
            synchronize = new Synchronize();
            report.add("synchronize was missing and was reset");
        }
        if (messages == null) {
            messages = new Messages();
            report.add("messages was missing and was reset");
        }
        general.validate(report);
        encounter.validate(report);
        itemDrop.validate(report);
        fishing.validate(report);
        battleRewards.validate(report);
        synchronize.validate(report);
        messages.validate(report);
        return report;
    }

    public static final class General {
        public boolean enabled = true;
        public boolean sendActivationMessages = true;
        public boolean sendProcMessages = true;
        public boolean checkWholeParty = false;
        public double nonLeadStrength = 0.5;
        public boolean debugLogging = false;
        public int abilityCheckIntervalTicks = 5;

        void validate(List<String> report) {
            abilityCheckIntervalTicks = ConfigValues.clamp(abilityCheckIntervalTicks, 1, 1200, "general.abilityCheckIntervalTicks", report);
            nonLeadStrength = ConfigValues.clamp(nonLeadStrength, 0.0, 1.0, 0.5, "general.nonLeadStrength", report);
        }
    }

    public static final class Encounter {
        public boolean enabled = true;
        public List<String> increasedRateAbilities = new ArrayList<>(List.of("arenatrap", "illuminate", "noguard"));
        public double increasedRateDelayMultiplier = 0.5;
        public List<String> decreasedRateAbilities = new ArrayList<>(List.of("infiltrator", "stench", "whitesmoke", "quickfeet", "sandveil", "snowcloak"));
        public double decreasedRateDelayMultiplier = 8.0;
        public Map<String, Double> abilityDelayMultipliers = new LinkedHashMap<>();
        public List<String> levelMatchAbilities = new ArrayList<>(List.of("hustle", "pressure", "vitalspirit"));
        public Map<String, String> typeForcingAbilities = defaultTypeForcing();
        public double typeForceChance = 0.51;
        public double typeForceRadius = 48.0;
        public double attributionRadius = 128.0;
        public List<String> genderLureAbilities = new ArrayList<>(List.of("cutecharm"));
        public double genderLureChance = 0.667;
        public String genderLureTrigger = "spawn";
        public List<String> spawnReductionAbilities = new ArrayList<>(List.of("intimidate", "keeneye"));
        public double spawnReductionChance = 0.5;
        public List<String> spawnReductionBuckets = new ArrayList<>(List.of("common", "uncommon"));
        public List<String> shinyLureAbilities = new ArrayList<>();
        public double shinyLureChance = 0.01;

        private static Map<String, String> defaultTypeForcing() {
            Map<String, String> map = new LinkedHashMap<>();
            map.put("flashfire", "fire");
            map.put("harvest", "grass");
            map.put("lightningrod", "electric");
            map.put("static", "electric");
            map.put("magnetpull", "steel");
            map.put("stormdrain", "water");
            map.put("swarm", "bug");
            return map;
        }

        void validate(List<String> report) {
            String p = "encounter.";
            increasedRateAbilities = ConfigValues.abilities(increasedRateAbilities, p + "increasedRateAbilities", report);
            decreasedRateAbilities = ConfigValues.abilities(decreasedRateAbilities, p + "decreasedRateAbilities", report);
            levelMatchAbilities = ConfigValues.abilities(levelMatchAbilities, p + "levelMatchAbilities", report);
            genderLureAbilities = ConfigValues.abilities(genderLureAbilities, p + "genderLureAbilities", report);
            spawnReductionAbilities = ConfigValues.abilities(spawnReductionAbilities, p + "spawnReductionAbilities", report);
            shinyLureAbilities = ConfigValues.abilities(shinyLureAbilities, p + "shinyLureAbilities", report);
            spawnReductionBuckets = ConfigValues.lowerCase(spawnReductionBuckets, p + "spawnReductionBuckets", report);
            typeForcingAbilities = ConfigValues.abilityMap(typeForcingAbilities, p + "typeForcingAbilities", report);
            abilityDelayMultipliers = ConfigValues.abilityDoubles(abilityDelayMultipliers, 0.01, 1000.0, p + "abilityDelayMultipliers", report);
            increasedRateDelayMultiplier = ConfigValues.clamp(increasedRateDelayMultiplier, 0.01, 1000.0, 0.5, p + "increasedRateDelayMultiplier", report);
            decreasedRateDelayMultiplier = ConfigValues.clamp(decreasedRateDelayMultiplier, 0.01, 1000.0, 8.0, p + "decreasedRateDelayMultiplier", report);
            typeForceChance = ConfigValues.clamp(typeForceChance, 0.0, 1.0, 0.51, p + "typeForceChance", report);
            typeForceRadius = ConfigValues.clamp(typeForceRadius, 1.0, 512.0, 48.0, p + "typeForceRadius", report);
            attributionRadius = ConfigValues.clamp(attributionRadius, 1.0, 1024.0, 128.0, p + "attributionRadius", report);
            genderLureChance = ConfigValues.clamp(genderLureChance, 0.0, 1.0, 0.667, p + "genderLureChance", report);
            genderLureTrigger = ConfigValues.choice(genderLureTrigger, "spawn", List.of("spawn", "capture"), p + "genderLureTrigger", report);
            spawnReductionChance = ConfigValues.clamp(spawnReductionChance, 0.0, 1.0, 0.5, p + "spawnReductionChance", report);
            shinyLureChance = ConfigValues.clamp(shinyLureChance, 0.0, 1.0, 0.01, p + "shinyLureChance", report);
        }
    }

    public static final class ItemDrop {
        public boolean enabled = true;
        public List<String> abilities = new ArrayList<>(List.of("compoundeyes", "superluck"));
        public double dropChanceMultiplier = 2.0;
        public Map<String, Double> abilityMultipliers = new LinkedHashMap<>();
        public double maxDropChancePercent = 100.0;

        void validate(List<String> report) {
            String p = "itemDrop.";
            abilities = ConfigValues.abilities(abilities, p + "abilities", report);
            abilityMultipliers = ConfigValues.abilityDoubles(abilityMultipliers, 0.0, 100.0, p + "abilityMultipliers", report);
            dropChanceMultiplier = ConfigValues.clamp(dropChanceMultiplier, 0.0, 100.0, 2.0, p + "dropChanceMultiplier", report);
            maxDropChancePercent = ConfigValues.clamp(maxDropChancePercent, 0.0, 100.0, 100.0, p + "maxDropChancePercent", report);
        }
    }

    public static final class Fishing {
        public boolean enabled = true;
        public List<String> abilities = new ArrayList<>(List.of("stickyhold", "suctioncups"));
        public double biteTimeMultiplier = 0.5;
        public Map<String, Double> abilityBiteTimeMultipliers = new LinkedHashMap<>();

        void validate(List<String> report) {
            String p = "fishing.";
            abilities = ConfigValues.abilities(abilities, p + "abilities", report);
            abilityBiteTimeMultipliers = ConfigValues.abilityDoubles(abilityBiteTimeMultipliers, 0.01, 10.0, p + "abilityBiteTimeMultipliers", report);
            biteTimeMultiplier = ConfigValues.clamp(biteTimeMultiplier, 0.01, 10.0, 0.5, p + "biteTimeMultiplier", report);
        }
    }

    public static final class BattleRewards {
        public boolean enabled = true;
        public HoneyGather honeyGather = new HoneyGather();
        public Pickup pickup = new Pickup();

        void validate(List<String> report) {
            if (honeyGather == null) {
                honeyGather = new HoneyGather();
                report.add("battleRewards.honeyGather was missing and was reset");
            }
            if (pickup == null) {
                pickup = new Pickup();
                report.add("battleRewards.pickup was missing and was reset");
            }
            honeyGather.validate(report);
            pickup.validate(report);
        }
    }

    public static final class HoneyGather {
        public boolean enabled = true;
        public List<String> abilities = new ArrayList<>(List.of("honeygather"));
        public String item = "minecraft:honey_bottle";
        public int levelStep = 10;
        public int chancePercentPerStep = 5;
        public int maxChancePercent = 100;
        public boolean onlyWhenHeldItemEmpty = true;

        void validate(List<String> report) {
            String p = "battleRewards.honeyGather.";
            abilities = ConfigValues.abilities(abilities, p + "abilities", report);
            item = ConfigValues.identifier(item, "minecraft:honey_bottle", p + "item", report);
            levelStep = ConfigValues.clamp(levelStep, 1, 100, p + "levelStep", report);
            chancePercentPerStep = ConfigValues.clamp(chancePercentPerStep, 0, 100, p + "chancePercentPerStep", report);
            maxChancePercent = ConfigValues.clamp(maxChancePercent, 0, 100, p + "maxChancePercent", report);
        }
    }

    public static final class Pickup {
        public boolean enabled = true;
        public List<String> abilities = new ArrayList<>(List.of("pickup"));
        public int chancePercent = 10;
        public boolean onlyWhenHeldItemEmpty = true;
        public boolean useBuiltInItemPool = true;
        public List<String> additionalItems = new ArrayList<>();
        public List<String> excludedItems = new ArrayList<>();

        void validate(List<String> report) {
            String p = "battleRewards.pickup.";
            abilities = ConfigValues.abilities(abilities, p + "abilities", report);
            chancePercent = ConfigValues.clamp(chancePercent, 0, 100, p + "chancePercent", report);
            additionalItems = ConfigValues.identifiers(additionalItems, p + "additionalItems", report);
            excludedItems = ConfigValues.identifiers(excludedItems, p + "excludedItems", report);
        }
    }

    public static final class Synchronize {
        public boolean enabled = true;
        public List<String> abilities = new ArrayList<>(List.of("synchronize"));
        public String trigger = "capture";
        public double chance = 1.0;

        void validate(List<String> report) {
            abilities = ConfigValues.abilities(abilities, "synchronize.abilities", report);
            trigger = ConfigValues.choice(trigger, "capture", List.of("spawn", "capture"), "synchronize.trigger", report);
            chance = ConfigValues.clamp(chance, 0.0, 1.0, 1.0, "synchronize.chance", report);
        }
    }

    public static final class Messages {
        public String activation = "Out-of-battle ability activated: {ability}. Wild encounter rate increased.";
        public String honeyGather = "{pokemon} found {item} with Honey Gather.";
        public String pickup = "{pokemon} picked up {item}.";
        public String synchronize = "{pokemon} synchronized its nature to {nature}.";

        void validate(List<String> report) {
            activation = ConfigValues.text(activation, "Out-of-battle ability activated: {ability}. Wild encounter rate increased.", "messages.activation", report);
            honeyGather = ConfigValues.text(honeyGather, "{pokemon} found {item} with Honey Gather.", "messages.honeyGather", report);
            pickup = ConfigValues.text(pickup, "{pokemon} picked up {item}.", "messages.pickup", report);
            synchronize = ConfigValues.text(synchronize, "{pokemon} synchronized its nature to {nature}.", "messages.synchronize", report);
        }
    }
}
