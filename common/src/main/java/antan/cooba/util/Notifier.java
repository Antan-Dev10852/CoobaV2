package antan.cooba.util;

import antan.cooba.Cooba;
import antan.cooba.preferences.PlayerPreferences;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class Notifier {
    private Notifier() {
    }

    public static void actionBar(ServerPlayer player, String template, String... keyValues) {
        if (!Cooba.config().general.sendProcMessages || template == null || template.isEmpty()) {
            return;
        }
        if (!PlayerPreferences.messagesEnabled(player.getUUID())) {
            return;
        }
        player.displayClientMessage(Component.literal(MessageTemplates.fill(template, keyValues)), true);
    }

    public static void chat(ServerPlayer player, String template, String... keyValues) {
        if (template == null || template.isEmpty()) {
            return;
        }
        if (!PlayerPreferences.messagesEnabled(player.getUUID())) {
            return;
        }
        player.sendSystemMessage(Component.literal(MessageTemplates.fill(template, keyValues)));
    }
}
