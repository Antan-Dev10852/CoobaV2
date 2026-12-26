package antan.cooba.command;

import antan.cooba.Cooba;
import antan.cooba.compat.CompatibilityGuard;
import antan.cooba.config.CoobaConfigLoader;
import antan.cooba.diagnostics.MixinDiagnostics;
import antan.cooba.preferences.PlayerPreferences;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class CoobaCommands {
    private CoobaCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal(Cooba.MOD_ID)
                .then(Commands.literal("reload")
                    .requires(source -> source.hasPermission(2))
                    .executes(CoobaCommands::reload))
                .then(Commands.literal("diagnostics")
                    .requires(source -> source.hasPermission(2))
                    .executes(CoobaCommands::diagnostics))
                .then(Commands.literal("status")
                    .executes(CoobaCommands::status))
                .then(Commands.literal("messages")
                    .executes(context -> messages(context, null))
                    .then(Commands.literal("on").executes(context -> messages(context, true)))
                    .then(Commands.literal("off").executes(context -> messages(context, false))))
        );
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        CoobaConfigLoader.Result result = Cooba.reloadConfig();
        if (result.failed()) {
            context.getSource().sendFailure(Component.literal("Cooba config was not reloaded: " + result.error()
                + ". The file was left untouched and the previous settings stay active."));
            return 0;
        }
        String message = result.report().isEmpty()
            ? "Cooba config reloaded."
            : "Cooba config reloaded. " + result.report().size() + " value(s) were corrected, see the server log.";
        context.getSource().sendSuccess(() -> Component.literal(message), true);
        return 1;
    }

    private static int diagnostics(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal(CompatibilityGuard.summary()), false);
        for (String line : MixinDiagnostics.report()) {
            context.getSource().sendSuccess(() -> Component.literal(line), false);
        }
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        for (String line : StatusReport.lines(player)) {
            context.getSource().sendSuccess(() -> Component.literal(line), false);
        }
        return 1;
    }

    private static int messages(CommandContext<CommandSourceStack> context, Boolean enabled) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        if (enabled != null) {
            PlayerPreferences.setMessagesEnabled(player.getUUID(), enabled);
        }
        boolean current = PlayerPreferences.messagesEnabled(player.getUUID());
        context.getSource().sendSuccess(() -> Component.literal("Cooba messages are " + (current ? "on" : "off") + "."), false);
        return 1;
    }
}
