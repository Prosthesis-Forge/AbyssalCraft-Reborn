package com.shinoow.abyssalcraft.content.equipment.network;

import com.shinoow.abyssalcraft.content.equipment.Rending;
import com.shinoow.abyssalcraft.content.equipment.enchant.EnchantmentEffects;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.core.network.LineEffectMessage;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.item.EnchantmentDataCompat;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Client to server: rends a creature with the staff in one hand, and with Multi-Rend the creatures around it. */
public class RendMessage implements NetworkChannel.ACPacket {

    private static final int LINE_TICKS = 8;
    private static final double LINE_RANGE = 128.0D;

    private final int target;
    private final InteractionHand hand;

    public RendMessage(int target, InteractionHand hand) {
        this.target = target;
        this.hand = hand;
    }

    public RendMessage(FriendlyByteBuf buf) {
        this(buf.readVarInt(), buf.readEnum(InteractionHand.class));
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(target);
        buf.writeEnum(hand);
    }

    @Override
    public void handle(NetworkChannel.Context ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) return;
        ItemStack stack = player.getItemInHand(hand);
        Rending rending = stack.getItem() instanceof Rending.Tool tool ? tool.rending(stack) : null;
        if (rending == null || !(player.level().getEntity(target) instanceof Mob creature)
            || !rend(rending, player, creature, stack)) return;
        double radius = EnchantmentEffects.multiRendRadius(
            EnchantmentDataCompat.read(stack).getOrDefault(ACRef.id("multi_rend"), 0));
        if (radius <= 0.0D) return;
        for (Mob nearby : player.level().getEntitiesOfClass(Mob.class, new AABB(creature.blockPosition()).inflate(radius),
                other -> other != creature)) {
            rend(rending, player, nearby, stack);
        }
    }

    private static boolean rend(Rending rending, ServerPlayer player, Mob creature, ItemStack stack) {
        if (!rending.rend(player, creature, stack)) return false;
        Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.4D));
        Vec3 end = creature.position().add(0.0D, creature.getBbHeight() * 0.55D, 0.0D);
        LineEffectMessage line = new LineEffectMessage(start, end, rending.lineStartColor(), rending.lineEndColor(), LINE_TICKS);
        for (ServerPlayer observer : ((ServerLevel) player.level()).players()) {
            if (observer.closerThan(player, LINE_RANGE)) ACNetwork.sendToPlayer(observer, line);
        }
        return true;
    }
}
