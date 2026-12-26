package antan.cooba.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NearestPickerTest {
    private static NearestPicker.Candidate<String> candidate(String name, double distance, boolean excluded) {
        return new NearestPicker.Candidate<>(name, distance * distance, excluded);
    }

    @Test
    void closestOfTwoPlayersInRangeWins() {
        Optional<NearestPicker.Pick<String>> pick = NearestPicker.pick(List.of(candidate("far", 40, false), candidate("near", 10, false)), 128.0);
        assertEquals("near", pick.get().value());
    }

    @Test
    void spectatorsAreSkippedEvenWhenCloser() {
        Optional<NearestPicker.Pick<String>> pick = NearestPicker.pick(List.of(candidate("spectator", 2, true), candidate("player", 30, false)), 128.0);
        assertEquals("player", pick.get().value());
    }

    @Test
    void playersOutsideTheRadiusAreIgnored() {
        assertTrue(NearestPicker.pick(List.of(candidate("away", 200, false)), 128.0).isEmpty());
    }

    @Test
    void playerExactlyOnTheRadiusCounts() {
        assertEquals("edge", NearestPicker.pick(List.of(candidate("edge", 128, false)), 128.0).get().value());
    }

    @Test
    void ties_keepTheFirstCandidate() {
        assertEquals("first", NearestPicker.pick(List.of(candidate("first", 10, false), candidate("second", 10, false)), 128.0).get().value());
    }

    @Test
    void emptyInputGivesNothing() {
        assertTrue(NearestPicker.pick(List.<NearestPicker.Candidate<String>>of(), 128.0).isEmpty());
    }
}
