package antan.cooba.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PlayerLookup {
    private PlayerLookup() {
    }

    public record Nearest(ServerPlayer player, double distanceSquared) {
    }

    public static Optional<Nearest> nearest(Level level, double x, double y, double z, double radius) {
        List<NearestPicker.Candidate<ServerPlayer>> candidates = new ArrayList<>();
        for (Player candidate : level.players()) {
            if (candidate instanceof ServerPlayer player) {
                candidates.add(new NearestPicker.Candidate<>(player, player.distanceToSqr(x, y, z), player.isSpectator()));
            }
        }
        return NearestPicker.pick(candidates, radius).map(pick -> new Nearest(pick.value(), pick.distanceSquared()));
    }
}
