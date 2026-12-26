package antan.cooba.compat;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class VersionCheck {
    private static final Pattern PATTERN = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.(\\d+))?");

    private VersionCheck() {
    }

    public enum Result {
        MATCH,
        NEWER_PATCH,
        OLDER_PATCH,
        DIFFERENT_MINOR,
        UNKNOWN
    }

    public static int[] parse(String version) {
        if (version == null) {
            return null;
        }
        Matcher matcher = PATTERN.matcher(version.trim());
        if (!matcher.find()) {
            return null;
        }
        int patch = matcher.group(3) == null ? 0 : Integer.parseInt(matcher.group(3));
        return new int[] {Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)), patch};
    }

    public static Result compare(String installed, String tested) {
        int[] a = parse(installed);
        int[] b = parse(tested);
        if (a == null || b == null) {
            return Result.UNKNOWN;
        }
        if (a[0] != b[0] || a[1] != b[1]) {
            return Result.DIFFERENT_MINOR;
        }
        if (a[2] < b[2]) {
            return Result.OLDER_PATCH;
        }
        if (a[2] > b[2]) {
            return Result.NEWER_PATCH;
        }
        return Result.MATCH;
    }
}
