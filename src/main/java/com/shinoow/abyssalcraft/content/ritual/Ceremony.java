package com.shinoow.abyssalcraft.content.ritual;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * A ritual that a player holds.
 *
 * @param offerings what lies on the eight pedestals, or lay there before the ritual took it
 */
public record Ceremony(Ritual ritual, ServerLevel level, RitualAltarBlockEntity altar, Player player, List<ItemStack> offerings) {

    public BlockPos pos() {
        return altar.getBlockPos();
    }

    /** The land that a ritual reaches. */
    public AABB surroundings() {
        return new AABB(pos()).inflate(16.0D, 3.0D, 16.0D);
    }

    /** Moves a creature that is not in the world yet onto the altar. */
    public void putOnAltar(Entity entity, float turn) {
        entity.absMoveTo(pos().getX() + 0.5D, pos().getY() + 1.0D, pos().getZ() + 0.5D, turn, 0.0F);
    }
}
