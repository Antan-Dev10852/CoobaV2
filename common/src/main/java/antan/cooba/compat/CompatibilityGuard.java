package antan.cooba.compat;

import antan.cooba.Cooba;

import java.util.Optional;

public final class CompatibilityGuard {
    public static final String TESTED_COBBLEMON = "1.8.4";

    private CompatibilityGuard() {
    }

    public static String summary() {
        Optional<String> installed = Cooba.platform().modVersion("cobblemon");
        if (installed.isEmpty()) {
            return "Cobblemon version could not be read (built against " + TESTED_COBBLEMON + ")";
        }
        VersionCheck.Result result = VersionCheck.compare(installed.get(), TESTED_COBBLEMON);
        return "Cobblemon " + installed.get() + " (built against " + TESTED_COBBLEMON + "): " + result.name();
    }

    public static void check() {
        Optional<String> installed = Cooba.platform().modVersion("cobblemon");
        if (installed.isEmpty()) {
            Cooba.LOGGER.warn("Could not read the installed Cobblemon version");
            return;
        }
        VersionCheck.Result result = VersionCheck.compare(installed.get(), TESTED_COBBLEMON);
        switch (result) {
            case DIFFERENT_MINOR -> Cooba.LOGGER.warn("Cobblemon {} differs from the tested version {}. Internal names used by Cooba may have changed, so some effects might not work. Run /cooba diagnostics to see which hooks are active.", installed.get(), TESTED_COBBLEMON);
            case OLDER_PATCH -> Cooba.LOGGER.warn("Cobblemon {} is older than the tested version {}. Some effects might not work.", installed.get(), TESTED_COBBLEMON);
            case UNKNOWN -> Cooba.LOGGER.warn("Could not compare Cobblemon version '{}' with the tested version {}", installed.get(), TESTED_COBBLEMON);
            default -> Cooba.LOGGER.info("Cobblemon {} (tested with {})", installed.get(), TESTED_COBBLEMON);
        }
    }
}
