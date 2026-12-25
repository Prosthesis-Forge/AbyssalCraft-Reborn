package com.shinoow.abyssalcraft.content.knowledge;

import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import com.shinoow.abyssalcraft.platform.player.MessageCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A writing that is used up by the reader, unless there is nothing in it they do not know. */
abstract class WritingItem extends ItemCompat {

    WritingItem() {
        super(ItemCompat.properties().stacksTo(1));
    }

    /** Teaches the reader and tells whether there was something new. */
    protected abstract boolean teach(ServerPlayer reader, ItemStack stack);

    @Override
    protected InteractionResult onUse(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer reader) {
            ItemStack stack = player.getItemInHand(hand);
            if (!teach(reader, stack)) {
                MessageCompat.statusLine(player, Component.translatable("message.abyssalcraft.knowledge.already_known"));
            } else if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionCompat.success(level);
    }
}
