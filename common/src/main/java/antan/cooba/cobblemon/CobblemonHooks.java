package antan.cooba.cobblemon;

import antan.cooba.reward.BattleRewards;
import antan.cooba.reward.CaptureEffects;
import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;

public final class CobblemonHooks {
    private CobblemonHooks() {
    }

    public static void register() {
        CobblemonEvents.BATTLE_VICTORY.subscribe(Priority.NORMAL, BattleRewards::onVictory);
        CobblemonEvents.POKEMON_CAPTURED.subscribe(Priority.NORMAL, CaptureEffects::onCaptured);
    }
}
