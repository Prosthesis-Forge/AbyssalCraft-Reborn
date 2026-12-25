package com.shinoow.abyssalcraft.content.knowledge;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.core.knowledge.ResearchAdvancements;
import com.shinoow.abyssalcraft.platform.player.PermissionCompat;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** {@code /acunlockallknowledge} opens the whole Necronomicon, or locks it again. */
public final class KnowledgeCommand {

    private KnowledgeCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("acunlockallknowledge")
            .requires(PermissionCompat.mayCheat())
            .executes(context -> toggle(context.getSource())));
    }

    private static int toggle(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean unlocked = ResearchAdvancements.setAllKnowledge(player, !NecroData.of(player).hasAllKnowledge());
        source.sendSuccess(() -> Component.translatable("message.abyssalcraft.knowledge."
            + (unlocked ? "all_unlocked" : "all_locked")), false);
        return Command.SINGLE_SUCCESS;
    }
}
