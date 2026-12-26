package antan.cooba.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AbilityNames {
    private AbilityNames() {
    }

    public static String normalize(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder(value.length());
        String lowered = value.toLowerCase(Locale.ROOT);
        for (int index = 0; index < lowered.length(); index++) {
            char character = lowered.charAt(index);
            if ((character >= 'a' && character <= 'z') || (character >= '0' && character <= '9')) {
                builder.append(character);
            }
        }
        return builder.toString();
    }

    public static List<String> normalizeAll(List<String> values) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            return result;
        }
        for (String value : values) {
            String normalized = normalize(value);
            if (!normalized.isEmpty() && !result.contains(normalized)) {
                result.add(normalized);
            }
        }
        return result;
    }
}
