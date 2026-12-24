package com.shinoow.abyssalcraft.content.ritual.network;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.content.ritual.item.InterdimensionalCageItem;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Asks to catch the creature a player looks at with the cage in their hand. */
public class InterdimensionalCageMessage implements NetworkChannel.ACPacket {

    private final int id;
    private final InteractionHand hand;

    public InterdimensionalCageMessage(int id, InteractionHand hand) {
        this.id = id;
        this.hand = hand;
    }

    public InterdimensionalCageMessage(FriendlyByteBuf buf) {
        this.id = buf.readVarInt();
        this.hand = buf.readVarInt() == 0 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(id);
        buf.writeVarInt(hand == InteractionHand.MAIN_HAND ? 0 : 1);
    }

    @Override
    public void handle(NetworkChannel.Context ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) return;
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof InterdimensionalCageItem cage)
            || InterdimensionalCageItem.hasCreature(stack)
            || !(player.level().getEntity(id) instanceof LivingEntity target)
            || target instanceof Player || !target.isAlive() || target.level() != player.level()
            || CreatureKinds.isBoss(target) || target.isPassenger() || target.isVehicle()
            || player.distanceToSqr(target) > 16.0D || !player.hasLineOfSight(target)
            || ComplexConfig.interdimensionalCageBlacklist().contains(
                BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()))) return;
        float cost = InterdimensionalCageItem.energyCost(target);
        if (cage.getContainedEnergy(stack) < cost) return;
        if (cage.consumeEnergy(stack, cost) + 0.001F >= cost) InterdimensionalCageItem.capture(stack, target);
    }
}
