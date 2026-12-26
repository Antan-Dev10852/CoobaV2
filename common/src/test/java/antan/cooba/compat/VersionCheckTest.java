package antan.cooba.compat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VersionCheckTest {
    @Test
    void sameVersionMatchesEvenWithMinecraftSuffix() {
        assertEquals(VersionCheck.Result.MATCH, VersionCheck.compare("1.8.4+1.21.1", "1.8.4"));
    }

    @Test
    void olderPatchIsFlagged() {
        assertEquals(VersionCheck.Result.OLDER_PATCH, VersionCheck.compare("1.8.1", "1.8.4"));
    }

    @Test
    void newerPatchIsFlaggedSeparately() {
        assertEquals(VersionCheck.Result.NEWER_PATCH, VersionCheck.compare("1.8.9", "1.8.4"));
    }

    @Test
    void differentMinorOrMajorIsFlagged() {
        assertEquals(VersionCheck.Result.DIFFERENT_MINOR, VersionCheck.compare("1.9.0", "1.8.4"));
        assertEquals(VersionCheck.Result.DIFFERENT_MINOR, VersionCheck.compare("2.0.0", "1.8.4"));
    }

    @Test
    void missingPatchCountsAsZero() {
        assertEquals(VersionCheck.Result.OLDER_PATCH, VersionCheck.compare("1.8", "1.8.4"));
    }

    @Test
    void garbageIsUnknown() {
        assertEquals(VersionCheck.Result.UNKNOWN, VersionCheck.compare("snapshot", "1.8.4"));
        assertEquals(VersionCheck.Result.UNKNOWN, VersionCheck.compare(null, "1.8.4"));
    }
}
