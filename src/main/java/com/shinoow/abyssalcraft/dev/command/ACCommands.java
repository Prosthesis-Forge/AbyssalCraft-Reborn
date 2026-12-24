package com.shinoow.abyssalcraft.dev.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.core.knowledge.ResearchAdvancements;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeSync;

/** The commands of the mod: {@code /acunlockallknowledge} opens the whole Necronomicon, or locks it again. */
public final class ACCommands {

    private ACCommands() {}

    /** Register every AbyssalCraft command onto the server dispatcher (called from {@code RegisterCommandsEvent}). */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("acunlockallknowledge")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> unlockAllKnowledge(ctx.getSource())));
    }

    private static int unlockAllKnowledge(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        NecroData data = NecroData.of(player);
        boolean unlock = toggleAllKnowledge(data);
        ResearchAdvancements.synchronize(player);
        KnowledgeSync.full(player);
        source.sendSuccess(() -> Component.literal(unlock
            ? "All knowledge has been unlocked!"
            : "All knowledge has been re-locked... kinda!"), false);
        return Command.SINGLE_SUCCESS;
    }

    static boolean toggleAllKnowledge(NecroData data) {
        data.setAllKnowledge(!data.hasAllKnowledge());
        return data.hasAllKnowledge();
    }
}
