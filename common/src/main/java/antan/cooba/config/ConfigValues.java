package antan.cooba.config;

import antan.cooba.util.AbilityNames;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class ConfigValues {
    private ConfigValues() {
    }

    static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    static double clamp(double value, double min, double max, double fallback) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return fallback;
        }
        return Math.max(min, Math.min(max, value));
    }

    static int clamp(int value, int min, int max, String path, List<String> report) {
        int result = clamp(value, min, max);
        if (result != value) {
            report.add(path + " was " + value + " and was changed to " + result + " (allowed " + min + " to " + max + ")");
        }
        return result;
    }

    static double clamp(double value, double min, double max, double fallback, String path, List<String> report) {
        double result = clamp(value, min, max, fallback);
        if (Double.compare(result, value) != 0) {
            report.add(path + " was " + value + " and was changed to " + result + " (allowed " + min + " to " + max + ")");
        }
        return result;
    }

    static List<String> abilities(List<String> values, String path, List<String> report) {
        if (values == null) {
            report.add(path + " was missing and was reset to an empty list");
            return new ArrayList<>();
        }
        List<String> result = AbilityNames.normalizeAll(values);
        for (String value : values) {
            if (value == null || AbilityNames.normalize(value).isEmpty()) {
                report.add(path + " contained an unusable entry '" + value + "' that was removed");
            }
        }
        return result;
    }

    static List<String> lowerCase(List<String> values, String path, List<String> report) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            report.add(path + " was missing and was reset to an empty list");
            return result;
        }
        for (String value : values) {
            if (value == null || value.isBlank()) {
                report.add(path + " contained an empty entry that was removed");
                continue;
            }
            String lowered = value.trim().toLowerCase(Locale.ROOT);
            if (!result.contains(lowered)) {
                result.add(lowered);
            }
        }
        return result;
    }

    static List<String> identifiers(List<String> values, String path, List<String> report) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            report.add(path + " was missing and was reset to an empty list");
            return result;
        }
        for (String value : values) {
            String trimmed = value == null ? "" : value.trim();
            if (ResourceLocation.tryParse(trimmed) == null) {
                report.add(path + " contained the invalid identifier '" + value + "' that was removed");
            } else if (!result.contains(trimmed)) {
                result.add(trimmed);
            }
        }
        return result;
    }

    static String identifier(String value, String fallback, String path, List<String> report) {
        String trimmed = value == null ? "" : value.trim();
        if (ResourceLocation.tryParse(trimmed) != null) {
            return trimmed;
        }
        report.add(path + " was the invalid identifier '" + value + "' and was reset to " + fallback);
        return fallback;
    }

    static Map<String, String> abilityMap(Map<String, String> values, String path, List<String> report) {
        Map<String, String> result = new LinkedHashMap<>();
        if (values == null) {
            report.add(path + " was missing and was reset to an empty map");
            return result;
        }
        for (Map.Entry<String, String> entry : values.entrySet()) {
            String key = AbilityNames.normalize(entry.getKey());
            String value = entry.getValue() == null ? "" : entry.getValue().trim().toLowerCase(Locale.ROOT);
            if (key.isEmpty() || value.isEmpty()) {
                report.add(path + " contained the unusable entry '" + entry.getKey() + "' that was removed");
            } else {
                result.put(key, value);
            }
        }
        return result;
    }

    static Map<String, Double> abilityDoubles(Map<String, Double> values, double min, double max, String path, List<String> report) {
        Map<String, Double> result = new LinkedHashMap<>();
        if (values == null) {
            return result;
        }
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            String key = AbilityNames.normalize(entry.getKey());
            Double value = entry.getValue();
            if (key.isEmpty() || value == null || Double.isNaN(value) || Double.isInfinite(value)) {
                report.add(path + " contained the unusable entry '" + entry.getKey() + "' that was removed");
                continue;
            }
            result.put(key, clamp(value, min, max, value, path + "." + key, report));
        }
        return result;
    }

    static String choice(String value, String fallback, List<String> allowed, String path, List<String> report) {
        String lowered = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        if (allowed.contains(lowered)) {
            return lowered;
        }
        report.add(path + " was '" + value + "' and was reset to '" + fallback + "' (allowed: " + String.join(", ", allowed) + ")");
        return fallback;
    }

    static String text(String value, String fallback, String path, List<String> report) {
        if (value == null) {
            report.add(path + " was missing and was reset to its default");
            return fallback;
        }
        return value;
    }
}
